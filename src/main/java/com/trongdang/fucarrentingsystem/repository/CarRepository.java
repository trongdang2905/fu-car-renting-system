package com.trongdang.fucarrentingsystem.repository;

import com.trongdang.fucarrentingsystem.entity.Car;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {

    @Query("""
                select count(c)
                from Car c
            """)
    long getNumberOfCars();

    @Query("""
                select c 
                from Car c 
                where c.carId < :id
                and c.statusCar in (
                com.trongdang.fucarrentingsystem.entity.StatusCar.AVAILABLE,
                com.trongdang.fucarrentingsystem.entity.StatusCar.RENTED)
                order by c.carId desc 
            """)
    List<Car> findByCursorMethod(@Param("id") Long id, Pageable pageable);

    @Query("""
                select (count(c) > 0)
                from Car c
                where c.carProducer.producerId = :id and c.carName = :name
            """)
    boolean checkCarByNameAndId(@Param("id") Long id, @Param("name") String name);
}
