package com.trongdang.fucarrentingsystem.dto.request;

import com.trongdang.fucarrentingsystem.entity.StatusCar;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateCarRequest {
    private Long carId;
    private String carName;
    private Long producerId;
    private int carModelYear;
    private String color;
    private int capacity;
    private double rentPrice;
    private LocalDate importDate;
    private StatusCar statusCar;
    private String description;
}
