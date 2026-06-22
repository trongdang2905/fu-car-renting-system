package com.trongdang.fucarrentingsystem.repository;

import com.trongdang.fucarrentingsystem.entity.CarRental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface CarRentingRepository extends JpaRepository<CarRental, Long> {
    @Query("""
            select count(c)
            from CarRental c
            """)
    long getNumberOfTransactions();

    @Query("""
                select sum(c.rentPrice)
                from CarRental c
                where c.pickupDate between :startDate and :endDate
            """)
    BigDecimal getTotalRevenueInMonth(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
                select (count (c) >0 )
                from CarRental c 
                where c.car.carId = :id 
            
            """)
    boolean checkCarRentalByCarId(@Param("id") Long carId);
}
