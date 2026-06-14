package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarProducer;
import java.util.List;



public interface HomeService {
    List<Car>  getCars();
    List<CarProducer> getCarProducers();
}
