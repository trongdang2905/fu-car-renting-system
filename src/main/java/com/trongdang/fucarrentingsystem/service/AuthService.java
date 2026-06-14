package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.entity.Customer;

public interface AuthService {
    Customer getCustomer(String email);
}
