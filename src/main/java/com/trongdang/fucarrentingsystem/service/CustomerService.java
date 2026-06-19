package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.response.CustomerPageResponseDTO;
import com.trongdang.fucarrentingsystem.entity.CarRental;
import com.trongdang.fucarrentingsystem.entity.Customer;

import java.util.List;

public interface CustomerService {
    Customer getCustomerById(Long id);
    List<CustomerPageResponseDTO> getCustomersByCursor(Long id);
    long countCustomers();
}
