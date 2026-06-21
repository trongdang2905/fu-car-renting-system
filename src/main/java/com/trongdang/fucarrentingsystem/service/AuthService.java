package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.request.RegisterAccountRequest;
import com.trongdang.fucarrentingsystem.dto.request.UpdateAccountRequest;
import com.trongdang.fucarrentingsystem.dto.response.RegisterAccountResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateAccountResponse;
import com.trongdang.fucarrentingsystem.entity.Customer;

public interface AuthService {
    Customer getCustomer(String email);
    RegisterAccountResponse registerAccount(RegisterAccountRequest registerAccountRequest);
    UpdateAccountResponse updateAccount(UpdateAccountRequest updateAccountRequest);
    void deleteCustomer(String email);
}
