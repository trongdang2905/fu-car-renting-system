package com.trongdang.fucarrentingsystem.service.implement;

import com.trongdang.fucarrentingsystem.dto.request.RegisterAccountRequest;
import com.trongdang.fucarrentingsystem.dto.request.UpdateAccountRequest;
import com.trongdang.fucarrentingsystem.dto.response.RegisterAccountResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateAccountResponse;
import com.trongdang.fucarrentingsystem.entity.Account;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.entity.Role;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import com.trongdang.fucarrentingsystem.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final CustomerRepository customerRepository;

    @Override
    public Customer getCustomer(String email) {
        return customerRepository.findByEmail(email);
    }

    @Override
    @Transactional
    public RegisterAccountResponse registerAccount(RegisterAccountRequest dto) {
        if (customerRepository.checkCustomerByEmail(dto.getEmail())) {
            return new RegisterAccountResponse(false, "Account already exists!");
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
        return new RegisterAccountResponse(true, "Account registered successfully!");
    }

    @Override
    @Transactional
    public UpdateAccountResponse updateAccount(UpdateAccountRequest updateAccountRequest) {
        Customer customer = customerRepository.findByEmail(updateAccountRequest.getEmail());
        customer.setCustomerName(updateAccountRequest.getCustomerName());
        customer.setMobile(updateAccountRequest.getPhone());
        customer.setBirthday(updateAccountRequest.getDateOfBirth());
        customer.setIdentityCard(updateAccountRequest.getIdCardNumber());
        customer.setLicenseNumber(updateAccountRequest.getLicenseNumber());
        customer.setLicenseDate(updateAccountRequest.getLicenseIssueDate());
        customerRepository.save(customer);
        return new UpdateAccountResponse(true, "Account updated successfully!");
    }

    @Override
    @Transactional
    public void deleteCustomer(String email) {
        Customer customer = customerRepository.findByEmail(email);
        customer.setActive(false);
        customerRepository.save(customer);
    }
}
