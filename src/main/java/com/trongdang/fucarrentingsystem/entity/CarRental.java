package com.trongdang.fucarrentingsystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "car_rental")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarRental implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "car_id")
    private Car car;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "pickup_date", nullable = false)
    private LocalDate pickupDate;

    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @Column(name = "rent_price", nullable = false)
    private BigDecimal rentPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_rental", nullable = false)
    private StatusRental statusRental;

    public long getRentalDays() {
        if (pickupDate == null || returnDate == null) {
            return 0;
        }

        return ChronoUnit.DAYS.between(pickupDate, returnDate);
    }

}
