package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.request.RentingRequestDTO;
import com.trongdang.fucarrentingsystem.dto.response.RentingResponseDTO;
import com.trongdang.fucarrentingsystem.entity.Car;
import org.springframework.web.bind.annotation.ModelAttribute;

public interface RentingService {
    RentingResponseDTO createCarRental(@ModelAttribute RentingRequestDTO rentingRequestDTO);
    Car getCarById(Long id);
}
