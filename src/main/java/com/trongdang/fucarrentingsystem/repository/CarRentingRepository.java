package com.trongdang.fucarrentingsystem.repository;

import com.trongdang.fucarrentingsystem.entity.CarRental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarRentingRepository extends JpaRepository<CarRental, Long> {

}
