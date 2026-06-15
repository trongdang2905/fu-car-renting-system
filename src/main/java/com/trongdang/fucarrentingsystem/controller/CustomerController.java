package com.trongdang.fucarrentingsystem.controller;


import com.trongdang.fucarrentingsystem.entity.CarRental;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Set;

@Controller
@RequiredArgsConstructor
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/my-rentals")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String getCustomerRentals(HttpSession session, Model model) {
        Customer customer = (Customer) session.getAttribute("customer");
        model.addAttribute("rentals", customer.getCarRentals());
        return "my-rentals";
    }
}
