package com.trongdang.fucarrentingsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
public class RentingResponseDTO {
    private String status;

    @Override
    public String toString() {
        return status;
    }
}
