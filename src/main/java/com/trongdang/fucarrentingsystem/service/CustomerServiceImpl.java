package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public Customer getCustomerById(Long id) {
        return customerRepository.findByIdWithRentals(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }
}
