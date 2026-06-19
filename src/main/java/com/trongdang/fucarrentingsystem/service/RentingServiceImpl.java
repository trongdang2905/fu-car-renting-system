package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.request.RentingRequestDTO;
import com.trongdang.fucarrentingsystem.dto.response.RentingResponseDTO;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarRental;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.entity.StatusRental;
import com.trongdang.fucarrentingsystem.repository.CarRentingRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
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
    public RentingResponseDTO createCarRental(RentingRequestDTO rentingRequestDTO) {

        //Check start Date was past?
        LocalDate now = LocalDate.now();
        if (rentingRequestDTO.getStartDate().isBefore(now)) {
            return new RentingResponseDTO("Start Date Not Valid!");
        }
        Customer customer = customerRepository.findById(rentingRequestDTO.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer Not Found!"));
        Car car = carRepository.findById(rentingRequestDTO.getCarId())
                .orElseThrow(() -> new RuntimeException("Car Not Found!"));
        int rentingDate = rentingRequestDTO.getEndDate().getDayOfYear() - rentingRequestDTO.getStartDate().getDayOfYear();
        CarRental carRental = new CarRental().builder()
                .car(car)
                .pickupDate(rentingRequestDTO.getStartDate())
                .customer(customer)
                .returnDate(rentingRequestDTO.getEndDate())
                .statusRental(StatusRental.CONFIRMED)
                .rentPrice(car.getRentPrice().multiply(BigDecimal.valueOf(rentingDate)))
                .build();
        carRentingRepository.save(carRental);
        return new RentingResponseDTO("Car Rental Created!");
    }

    @Override
    public Car getCarById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car Not Found!"));
    }
}
