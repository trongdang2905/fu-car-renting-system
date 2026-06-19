package com.trongdang.fucarrentingsystem.controller;

import com.trongdang.fucarrentingsystem.dto.request.RentingRequestDTO;
import com.trongdang.fucarrentingsystem.dto.response.RentingResponseDTO;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.service.RentingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/rentals")
public class RentingController {

    private final RentingService rentingService;


    @GetMapping("/booking/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String getBooking(@PathVariable Long id, Model model) {
        Car car = rentingService.getCarById(id);
        model.addAttribute("car", car);
        return "renting-form";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String createBooking(@ModelAttribute RentingRequestDTO rentingRequestDTO, Model model) {
        RentingResponseDTO res = rentingService.createCarRental(rentingRequestDTO);
        Car car = rentingService.getCarById(rentingRequestDTO.getCarId());
        System.out.println(res);
        model.addAttribute("rentingResponseDTO", res);
        model.addAttribute("car", car);
        return "renting-form";
    }
}
