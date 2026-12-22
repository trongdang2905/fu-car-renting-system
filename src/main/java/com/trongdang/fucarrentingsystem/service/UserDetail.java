package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetail implements UserDetailsService {

    private final CustomerRepository customerRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmail(username);
        if (customer == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        // Deleted customers are only deactivated (is_active = false), so block their login here.
        // Spring Security then rejects the login with a DisabledException.
        return User.withUsername(customer.getEmail())
                .password(customer.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + customer.getAccount().getRole())))
                .disabled(!customer.isAccountActive())
                .build();
    }
}
