package com.trongdang.fucarrentingsystem.dto.response;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerPageResponseDTO implements Comparable<CustomerPageResponseDTO> {
    @Override
    public int compareTo(CustomerPageResponseDTO o) {
        return this.getId().compareTo(o.getId());
    }

    private Long id;
    private String name;
    private String identityCard;
    private String phone;
    private String email;
    private LocalDate birthday;
    private String licenseNumber;
    private LocalDate licenseDate;
    private boolean isActive;

    public String getCustomLicenseDate() {
        return "Cấp ngày " + licenseDate;
    }
}
