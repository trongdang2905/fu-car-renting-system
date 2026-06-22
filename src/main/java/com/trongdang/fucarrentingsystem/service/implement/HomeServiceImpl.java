package com.trongdang.fucarrentingsystem.service.implement;

import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarProducer;
import com.trongdang.fucarrentingsystem.repository.CarProducerRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import com.trongdang.fucarrentingsystem.service.HomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {

    private final CarRepository carRepository;
    private final CarProducerRepository carProducerRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public List<Car> getCars() {
        List<Car> cars = (List<Car>) redisTemplate.opsForValue().get("alls");
        if (cars != null) {
            return cars;
        }
        cars = carRepository.findAll();
        redisTemplate.opsForValue().set("alls", cars);
        redisTemplate.expire("alls", 10, TimeUnit.MINUTES);
        return carRepository.findAll();
    }

    @Override
    public List<CarProducer> getCarProducers() {
        List<CarProducer> carProducers = (List<CarProducer>) redisTemplate.opsForValue().get("allCarProducers");
        if (carProducers != null) {
            return carProducers;
        }
        carProducers = carProducerRepository.findAll();
        redisTemplate.opsForValue().set("allCarProducers", carProducers);
        redisTemplate.expire("allCarProducers", 10, TimeUnit.MINUTES);
        return carProducerRepository.findAll();
    }
}
