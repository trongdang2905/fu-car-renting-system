package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.response.CustomerPageResponseDTO;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;


import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public Customer getCustomerById(Long id) {
        return customerRepository.findByIdWithRentals(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    @Override
    public List<CustomerPageResponseDTO> getCustomersByCursor(Long id) {
        Pageable pageable = PageRequest.of(0, 10);

        long size = customerRepository.count();

        long totalPages = (long) Math.ceil((double) size / 10);
        int pageSize = (int) size - (id.intValue() - 1) * 10;
        if (totalPages == id) {
            pageable = PageRequest.of(0, pageSize);
        }

        List<CustomerPageResponseDTO> customers = customerRepository.findListCustomerPageByCursor(id * 10 + 1, pageable)
                .stream()
                .map(customer -> CustomerPageResponseDTO.builder()
                        .id(customer.getCustomerId())
                        .name(customer.getCustomerName())
                        .identityCard(customer.getIdentityCard())
                        .phone(customer.getMobile())
                        .email(customer.getEmail())
                        .birthday(customer.getBirthday())
                        .licenseNumber(customer.getLicenseNumber())
                        .licenseDate(customer.getLicenseDate())
                        .build())
                .collect(Collectors.toList());
        Collections.sort(customers);
        return customers;
    }

    @Override
    public long countCustomers() {
        return customerRepository.count();
    }
}
