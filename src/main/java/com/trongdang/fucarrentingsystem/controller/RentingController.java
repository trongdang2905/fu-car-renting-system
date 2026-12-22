package com.trongdang.fucarrentingsystem.controller;

import com.trongdang.fucarrentingsystem.dto.request.RentingRequest;
import com.trongdang.fucarrentingsystem.dto.response.RentingResponse;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.service.AuthService;
import com.trongdang.fucarrentingsystem.service.RentingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@RequestMapping("/rentals")
public class RentingController {

    private final RentingService rentingService;
    private final AuthService authService;


    @GetMapping("/booking/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String getBooking(@PathVariable Long id, Model model) {
        Car car = rentingService.getCarById(id);
        model.addAttribute("car", car);
        return "renting-form";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String createBooking(@ModelAttribute RentingRequest rentingRequest, Principal principal, Model model) {
        // Never trust a customerId sent by the browser: anyone could edit the form and
        // book under another customer's account. Use the signed-in customer instead.
        Customer customer = authService.getCustomer(principal.getName());
        rentingRequest.setCustomerId(customer.getCustomerId());

        RentingResponse res = rentingService.createCarRental(rentingRequest);
        Car car = rentingService.getCarById(rentingRequest.getCarId());
        model.addAttribute("rentingResponseDTO", res);
        model.addAttribute("car", car);
        return "renting-form";
    }
}
