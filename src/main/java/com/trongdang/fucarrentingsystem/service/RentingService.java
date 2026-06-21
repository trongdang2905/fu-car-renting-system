package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.request.RentingRequest;
import com.trongdang.fucarrentingsystem.dto.response.RentingResponse;
import com.trongdang.fucarrentingsystem.entity.Car;
import org.springframework.web.bind.annotation.ModelAttribute;

public interface RentingService {
    RentingResponse createCarRental(@ModelAttribute RentingRequest rentingRequest);
    Car getCarById(Long id);
}
