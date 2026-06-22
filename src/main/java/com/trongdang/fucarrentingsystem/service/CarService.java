package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.dto.request.AddCarRequest;
import com.trongdang.fucarrentingsystem.dto.request.UpdateCarRequest;
import com.trongdang.fucarrentingsystem.dto.response.AddCarResponse;
import com.trongdang.fucarrentingsystem.dto.response.CarPageResponse;
import com.trongdang.fucarrentingsystem.dto.response.DeleteCarResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateCarResponse;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarProducer;

import java.util.List;

public interface CarService {
    Car findById(Long id);
    List<CarPageResponse> findByCursor(Long id);
    long countCars();
    List<CarProducer> findCarProducers();
    AddCarResponse addCar(AddCarRequest dto);
    UpdateCarResponse updateCar(UpdateCarRequest dto);
    DeleteCarResponse deleteCar(Long carId);
}
