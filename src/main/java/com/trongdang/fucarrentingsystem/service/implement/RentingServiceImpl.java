package com.trongdang.fucarrentingsystem.service.implement;

import com.trongdang.fucarrentingsystem.dto.request.RentingRequest;
import com.trongdang.fucarrentingsystem.dto.request.UpdateRentalRequest;
import com.trongdang.fucarrentingsystem.dto.response.DeleteRentalResponse;
import com.trongdang.fucarrentingsystem.dto.response.RentingResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateRentalResponse;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarRental;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.entity.StatusRental;
import com.trongdang.fucarrentingsystem.repository.CarRentingRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import com.trongdang.fucarrentingsystem.service.RentingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class RentingServiceImpl implements RentingService {

    private final CarRentingRepository carRentingRepository;
    private final CustomerRepository customerRepository;
    private final CarRepository carRepository;

    @Override
    public RentingResponse createCarRental(RentingRequest rentingRequest) {

        LocalDate startDate = rentingRequest.getStartDate();
        LocalDate endDate = rentingRequest.getEndDate();
        if (startDate == null || endDate == null) {
            return new RentingResponse("Start Date and End Date are required!");
        }
        if (startDate.isBefore(LocalDate.now())) {
            return new RentingResponse("Start Date Not Valid!");
        }
        if (!endDate.isAfter(startDate)) {
            return new RentingResponse("End Date must be after Start Date!");
        }
        Customer customer = customerRepository.findById(rentingRequest.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer Not Found!"));
        Car car = carRepository.findById(rentingRequest.getCarId())
                .orElseThrow(() -> new RuntimeException("Car Not Found!"));
        if (carRentingRepository.isCarBooked(car.getCarId(), startDate, endDate)) {
            return new RentingResponse("Car is already booked for these dates!");
        }
        // ChronoUnit works across years; getDayOfYear() differences went negative after New Year.
        long rentalDays = ChronoUnit.DAYS.between(startDate, endDate);
        CarRental carRental = CarRental.builder()
                .car(car)
                .pickupDate(startDate)
                .customer(customer)
                .returnDate(endDate)
                .statusRental(StatusRental.CONFIRMED)
                .rentPrice(car.getRentPrice().multiply(BigDecimal.valueOf(rentalDays)))
                .build();
        carRentingRepository.save(carRental);
        return new RentingResponse("Car Rental Created!");
    }

    @Override
    public Car getCarById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car Not Found!"));
    }

    @Override
    public List<CarRental> getCarRentals(Long id) {

        Pageable pageable = PageRequest.of(0, 10);
        long size = carRentingRepository.getNumberOfTransactions();
        long totalPages = (long) Math.ceil((double) size / 10);
        int pageSize = (int) size - (id.intValue() - 1) * 10;
        if (totalPages == id) {
            pageable = PageRequest.of(0, pageSize);
        }
        List<CarRental> carRentals = carRentingRepository.findByIdWithCursor(id * 10 + 1, pageable);
        return carRentals;
    }

    @Override
    public long countCarRentals() {
        return carRentingRepository.getNumberOfTransactions();
    }

    @Override
    public Map<String, Long> getNumberOfStatus() {
        Map<String, Long> map = new HashMap<>();
        map.put("total", carRentingRepository.getNumberOfTransactions());
        map.put("active", carRentingRepository.getNumberOfActiveCarRentals());
        map.put("completed", carRentingRepository.getNumberOfCompletedCarRentals());
        map.put("pending", carRentingRepository.getNumberOfPendingCarRentals());
        return map;
    }

    @Override
    public UpdateRentalResponse updateCarRental(UpdateRentalRequest updateRentalRequest) {
        CarRental carRental = carRentingRepository.findByID(updateRentalRequest.getRentalId());
        if (carRental == null) {
            return new UpdateRentalResponse(false, "Car Rental Not Found!");
        }
        carRental.setStatusRental(updateRentalRequest.getStatusRental());
        carRentingRepository.save(carRental);
        return new UpdateRentalResponse(true, "Car Rental Updated!");
    }

    @Override
    public DeleteRentalResponse deleteCarRental(Long id) {
        CarRental carRental = carRentingRepository.findByID(id);
        if (carRental == null) {
            return new DeleteRentalResponse(false, "Car Rental Not Found!");
        }
        carRental.setStatusRental(StatusRental.DELETED);
        carRentingRepository.save(carRental);
        return new DeleteRentalResponse(true, "Car Rental Deleted!");
    }


}
