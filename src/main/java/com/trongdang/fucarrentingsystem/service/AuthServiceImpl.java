package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private CustomerRepository customerRepository;

    @Override
    public Customer getCustomer(String email) {
        return customerRepository.findByEmail(email);
    }
}
