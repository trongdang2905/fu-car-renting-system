package com.trongdang.fucarrentingsystem.dto.response;

import lombok.AllArgsConstructor;

@AllArgsConstructor

public class RegisterAccountResponseDTO {
    private String status;

    @Override
    public String toString() {
        return status;
    }
}
