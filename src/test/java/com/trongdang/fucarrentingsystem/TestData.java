package com.trongdang.fucarrentingsystem;

import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarProducer;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.entity.StatusCar;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

public final class TestData {
    private TestData() {
    }

    public static CarProducer producer() {
        CarProducer producer = new CarProducer();
        producer.setProducerName("Toyota");
        producer.setAddress("Toyota City");
        producer.setCountry("Japan");
        return producer;
    }

    public static Car car(Long id, CarProducer producer, long pricePerDay) {
        return Car.builder()
                .carId(id)
                .carName("Vios")
                .carModelYear(2024)
                .color("White")
                .capacity(5)
                .description("Sedan")
                .importDate(LocalDate.of(2024, 1, 1))
                .carProducer(producer)
                .rentPrice(BigDecimal.valueOf(pricePerDay))
                .statusCar(StatusCar.AVAILABLE)
                .images(new ArrayList<>())
                .build();
    }

    public static Customer customer(Long id) {
        return Customer.builder()
                .customerId(id)
                .customerName("Nguyen Van A")
                .mobile("0900000000")
                .birthday(LocalDate.of(2000, 1, 1))
                .identityCard("001200000000")
                .licenseNumber("B2-000001")
                .licenseDate(LocalDate.of(2020, 1, 1))
                .email("a@example.com")
                .password("hashed")
                .build();
    }
}
