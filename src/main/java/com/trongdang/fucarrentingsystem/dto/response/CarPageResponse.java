package com.trongdang.fucarrentingsystem.dto.response;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarPageResponse implements Comparable<CarPageResponse> {
    private Long id;
    private String name;
    private String carProducer;
    private String carModelYear;
    private String color;
    private int availableSeats;
    private String rentPrice;
    private String status;
    private LocalDate importDate;
    private String description;
    private String imageUrl;

    @Override
    public int compareTo(CarPageResponse o) {
        return this.getId().compareTo(o.getId());
    }
}
