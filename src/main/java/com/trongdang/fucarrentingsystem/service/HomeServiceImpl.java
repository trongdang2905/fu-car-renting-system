package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarProducer;
import com.trongdang.fucarrentingsystem.repository.CarProducerRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {

    private final CarRepository carRepository;
    private final CarProducerRepository carProducerRepository;

    @Override
    public List<Car> getCars() {
        return carRepository.findAll();
    }

    @Override
    public List<CarProducer> getCarProducers() {
        return carProducerRepository.findAll();
    }
}
