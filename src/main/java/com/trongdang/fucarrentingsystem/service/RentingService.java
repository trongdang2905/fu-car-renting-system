package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.request.RentingRequest;
import com.trongdang.fucarrentingsystem.dto.request.UpdateRentalRequest;
import com.trongdang.fucarrentingsystem.dto.response.DeleteRentalResponse;
import com.trongdang.fucarrentingsystem.dto.response.RentingResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateRentalResponse;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarRental;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Map;

public interface RentingService {
    RentingResponse createCarRental(@ModelAttribute RentingRequest rentingRequest);
    Car getCarById(Long id);
    List<CarRental> getCarRentals(Long id);
    long countCarRentals();
    Map<String, Long> getNumberOfStatus();
    UpdateRentalResponse updateCarRental(UpdateRentalRequest updateRentalRequest);
    DeleteRentalResponse deleteCarRental(Long id);
}
