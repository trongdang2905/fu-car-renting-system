package com.trongdang.fucarrentingsystem.service.implement;

import com.trongdang.fucarrentingsystem.dto.request.RentingRequest;
import com.trongdang.fucarrentingsystem.dto.response.RentingResponse;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarRental;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.entity.StatusRental;
import com.trongdang.fucarrentingsystem.repository.CarRentingRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import com.trongdang.fucarrentingsystem.service.RentingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;


@Service
@RequiredArgsConstructor
public class RentingServiceImpl implements RentingService {

    private final CarRentingRepository carRentingRepository;
    private final CustomerRepository customerRepository;
    private final CarRepository carRepository;

    @Override
    public RentingResponse createCarRental(RentingRequest rentingRequest) {

        //Check start Date was past?
        LocalDate now = LocalDate.now();
        if (rentingRequest.getStartDate().isBefore(now)) {
            return new RentingResponse("Start Date Not Valid!");
        }
        Customer customer = customerRepository.findById(rentingRequest.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer Not Found!"));
        Car car = carRepository.findById(rentingRequest.getCarId())
                .orElseThrow(() -> new RuntimeException("Car Not Found!"));
        int rentingDate = rentingRequest.getEndDate().getDayOfYear() - rentingRequest.getStartDate().getDayOfYear();
        CarRental carRental = new CarRental().builder()
                .car(car)
                .pickupDate(rentingRequest.getStartDate())
                .customer(customer)
                .returnDate(rentingRequest.getEndDate())
                .statusRental(StatusRental.CONFIRMED)
                .rentPrice(car.getRentPrice().multiply(BigDecimal.valueOf(rentingDate)))
                .build();
        carRentingRepository.save(carRental);
        return new RentingResponse("Car Rental Created!");
    }

    @Override
    public Car getCarById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car Not Found!"));
    }
}
