package com.trongdang.fucarrentingsystem.service;

import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public Car findById(Long id) {

        Car car = (Car) redisTemplate.opsForValue().get("car:" + id);
        if (car != null) {
            return car;
        }

        car = carRepository.findById(id).orElse(null);
        redisTemplate.opsForValue().set("car:" + id, car);
        redisTemplate.expire("car:" + id, 10, TimeUnit.MINUTES);

        return carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found"));
    }
}
