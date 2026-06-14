package com.trongdang.fucarrentingsystem.repository;

import com.trongdang.fucarrentingsystem.entity.CarProducer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarProducerRepository extends JpaRepository<CarProducer, Long> {
}
