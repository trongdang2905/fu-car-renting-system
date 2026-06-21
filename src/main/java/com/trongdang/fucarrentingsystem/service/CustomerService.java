package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.response.CustomerPageResponse;
import com.trongdang.fucarrentingsystem.entity.Customer;

import java.util.List;

public interface CustomerService {
    Customer getCustomerById(Long id);
    List<CustomerPageResponse> getCustomersByCursor(Long id);
    long countCustomers();
}
