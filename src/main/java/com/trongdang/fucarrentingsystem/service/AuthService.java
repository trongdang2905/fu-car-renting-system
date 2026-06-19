package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.request.RegisterAccountRequestDTO;
import com.trongdang.fucarrentingsystem.dto.response.RegisterAccountResponseDTO;
import com.trongdang.fucarrentingsystem.entity.Customer;

public interface AuthService {
    Customer getCustomer(String email);
    RegisterAccountResponseDTO registerAccount(RegisterAccountRequestDTO registerAccountRequestDTO);
}
