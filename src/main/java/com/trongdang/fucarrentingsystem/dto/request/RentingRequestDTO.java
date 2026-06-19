package com.trongdang.fucarrentingsystem.dto.request;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentingRequestDTO {
    private Long customerId;
    private Long carId;
    private LocalDate startDate;
    private LocalDate endDate;
}
