package com.trongdang.fucarrentingsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RegisterAccountResponse {

    private boolean success;
    private String status;

    @Override
    public String toString() {
        return status;
    }
}
