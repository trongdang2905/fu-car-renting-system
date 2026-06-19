package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.request.RegisterAccountRequestDTO;
import com.trongdang.fucarrentingsystem.dto.response.RegisterAccountResponseDTO;
import com.trongdang.fucarrentingsystem.entity.Account;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.entity.Role;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final CustomerRepository customerRepository;

    @Override
    public Customer getCustomer(String email) {
        return customerRepository.findByEmail(email);
    }

    @Override
    public RegisterAccountResponseDTO registerAccount(RegisterAccountRequestDTO dto) {
        if (customerRepository.checkCustomerByEmail(dto.getEmail())) {
            return new RegisterAccountResponseDTO("Account already exists!");
        }
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        Account account = new Account();
        account.setName(dto.getEmail());
        account.setRole(Role.CUSTOMER);
        Customer customer = new Customer().builder()
                .customerName(dto.getCustomerName())
                .mobile(dto.getPhone())
                .birthday(dto.getDateOfBirth())
                .identityCard(dto.getIdCardNumber())
                .licenseNumber(dto.getLicenseNumber())
                .licenseDate(dto.getLicenseIssueDate())
                .email(dto.getEmail())
                .password(encodedPassword)
                .account(account)
                .build();
        customerRepository.save(customer);
        return new RegisterAccountResponseDTO("Account registered successfully!");
    }
}
