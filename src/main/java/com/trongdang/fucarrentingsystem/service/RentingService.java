package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.RentingRequestDTO;
import com.trongdang.fucarrentingsystem.dto.RentingResponseDTO;
import com.trongdang.fucarrentingsystem.entity.Car;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

public interface RentingService {
    RentingResponseDTO createCarRental(@ModelAttribute RentingRequestDTO rentingRequestDTO);
    Car getCarById(Long id);
}
