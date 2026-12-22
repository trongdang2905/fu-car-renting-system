package com.trongdang.fucarrentingsystem.service.implement;

import com.trongdang.fucarrentingsystem.dto.request.AddCarRequest;
import com.trongdang.fucarrentingsystem.dto.request.UpdateCarRequest;
import com.trongdang.fucarrentingsystem.dto.response.AddCarResponse;
import com.trongdang.fucarrentingsystem.dto.response.CarPageResponse;
import com.trongdang.fucarrentingsystem.dto.response.DeleteCarResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateCarResponse;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarImage;
import com.trongdang.fucarrentingsystem.entity.CarProducer;
import com.trongdang.fucarrentingsystem.entity.StatusCar;
import com.trongdang.fucarrentingsystem.repository.CarProducerRepository;
import com.trongdang.fucarrentingsystem.repository.CarRentingRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import com.trongdang.fucarrentingsystem.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final CarProducerRepository carProducerRepository;
    private final CarRentingRepository carRentingRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public Car findById(Long id) {

        Car cached = (Car) redisTemplate.opsForValue().get(cacheKey(id));
        if (cached != null) {
            return cached;
        }

        Car car = carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found"));
        redisTemplate.opsForValue().set(cacheKey(id), car, 10, TimeUnit.MINUTES);
        return car;
    }

    private static String cacheKey(Long carId) {
        return "car:" + carId;
    }

    /** Called after every change so the car detail page never shows stale data. */
    private void evictCache(Long carId) {
        redisTemplate.delete(cacheKey(carId));
    }

    @Override
    public List<CarPageResponse> findByCursor(Long id) {
        Pageable pageable = PageRequest.of(0, 10);

        long size = carRepository.getNumberOfCars();

        long totalPages = (long) Math.ceil((double) size / 10);
        int pageSize = (int) size - (id.intValue() - 1) * 10;
        if (totalPages == id) {
            pageable = PageRequest.of(0, pageSize);
        }
        List<CarPageResponse> list = carRepository.findByCursorMethod(id * 10 + 1, pageable)
                .stream()
                .map(car -> CarPageResponse.builder()
                        .id(car.getCarId())
                        .name(car.getCarName())
                        .carProducer(car.getCarProducer().getProducerName())
                        .carModelYear(Integer.toString(car.getCarModelYear()))
                        .color(car.getColor())
                        .availableSeats(car.getCapacity())
                        .rentPrice(formatVNDText(car.getRentPrice()))
                        .status(car.getStatusCar().toString())
                        .description(car.getDescription())
                        .importDate(car.getImportDate())
                        .imageUrl(car.getImages().get(0).getImageUrl())
                        .build())
                .collect(Collectors.toList());
        Collections.sort(list);
        return list;
    }

    @Override
    public long countCars() {
        return carRepository.getNumberOfCars();
    }

    @Override
    public List<CarProducer> findCarProducers() {
        return carProducerRepository.findAll();
    }

    @Override
    public AddCarResponse addCar(AddCarRequest dto) {
        if (carRepository.checkCarByNameAndId(dto.getProducerId(), dto.getCarName())) {
            return new AddCarResponse(false, "Car already exists!");
        }
        CarProducer carProducer = carProducerRepository.findByID(dto.getProducerId());


        Car car = new Car().builder()
                .carName(dto.getCarName())
                .carProducer(carProducer)
                .carModelYear(dto.getCarModelYear())
                .color(dto.getColor())
                .importDate(dto.getImportDate())
                .description(dto.getDescription())
                .statusCar(dto.getStatusCar())
                .capacity(dto.getCapacity())
                .rentPrice(BigDecimal.valueOf(dto.getRentPrice()))
                .build();
        List<CarImage> images = new ArrayList<>();
        CarImage carImage = new CarImage();
        carImage.setCar(car);
        carImage.setImageUrl("https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?w=800");
        images.add(carImage);
        car.setImages(images);
        carRepository.save(car);
        return new AddCarResponse(true, "Car added successfully!");
    }

    @Override
    public UpdateCarResponse updateCar(UpdateCarRequest dto) {
        Optional<Car> optCar = carRepository.findById(dto.getCarId());
        if (optCar.isEmpty()) {
            return new UpdateCarResponse(false, "Car not found!");
        }

        Car car = optCar.get();

        CarProducer carProducer = carProducerRepository.findByID(dto.getProducerId());
        car.setCarName(dto.getCarName());
        car.setCarProducer(carProducer);
        car.setCarModelYear(dto.getCarModelYear());
        car.setColor(dto.getColor());
        car.setCapacity(dto.getCapacity());
        car.setRentPrice(BigDecimal.valueOf(dto.getRentPrice()));
        car.setImportDate(dto.getImportDate());
        car.setStatusCar(dto.getStatusCar());
        car.setDescription(dto.getDescription());
        carRepository.save(car);
        evictCache(car.getCarId());
        return new UpdateCarResponse(true, "Car updated successfully!");
    }

    @Override
    public DeleteCarResponse deleteCar(Long carId) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> {
                    throw new RuntimeException("Car not found!");
                });
        // A car with rental history is only deactivated, so past rentals still show it.
        if (carRentingRepository.checkCarRentalByCarId(carId)) {
            car.setStatusCar(StatusCar.INACTIVE);
        } else {
            car.setStatusCar(StatusCar.DELETED);
        }
        carRepository.save(car);
        evictCache(carId);
        return new DeleteCarResponse(true, "Car deleted successfully!");
    }

    private String formatVNDText(BigDecimal rentPrice) {
        Locale VIETNAM_LOCALE = new Locale("vi", "VN");
        if (rentPrice == null) return "0 VNĐ";
        NumberFormat formatter = NumberFormat.getNumberInstance(VIETNAM_LOCALE);
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        return formatter.format(rentPrice) + " VNĐ";
    }
}
