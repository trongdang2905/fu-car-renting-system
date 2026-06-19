package com.trongdang.fucarrentingsystem.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterAccountRequestDTO {
    private String customerName;
    private String phone;
    private LocalDate dateOfBirth;
    private String idCardNumber;
    private String licenseNumber;
    private LocalDate licenseIssueDate;
    private String email;
    private String password;
}
