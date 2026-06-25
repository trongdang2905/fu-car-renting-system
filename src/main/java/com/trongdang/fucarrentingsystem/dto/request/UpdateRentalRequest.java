package com.trongdang.fucarrentingsystem.dto.request;

import com.trongdang.fucarrentingsystem.entity.StatusRental;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRentalRequest {
    private Long rentalId;
    private StatusRental statusRental;
}
