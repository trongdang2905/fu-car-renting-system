package com.trongdang.fucarrentingsystem.repository;

import com.trongdang.fucarrentingsystem.entity.CarRental;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CarRentingRepository extends JpaRepository<CarRental, Long> {
    @Query("""
            select count(c)
            from CarRental c
            """)
    long getNumberOfTransactions();

    @Query("""
            select count(c)
            from CarRental c
            where c.statusRental = 'ACTIVE'
            """)
    long getNumberOfActiveCarRentals();


    @Query("""
            select count(c)
            from CarRental c
                        where c.statusRental = 'COMPLETED'
            """)
    long getNumberOfCompletedCarRentals();

    @Query("""
            select count(c)
            from CarRental c
                        where c.statusRental = 'PENDING'
            """)
    long getNumberOfPendingCarRentals();


    @Query("""
                select sum(c.rentPrice)
                from CarRental c
                where c.pickupDate between :startDate and :endDate
            """)
    BigDecimal getTotalRevenue(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
                select (count (c) >0 )
                from CarRental c 
                where c.car.carId = :id 
            
            """)
    boolean checkCarRentalByCarId(@Param("id") Long carId);


    @Query("""
                select c
                from CarRental c 
                where c.id < :id and c.statusRental <> 'DELETED'
                order by c.id desc 
            """)
    List<CarRental> findByIdWithCursor(@Param("id") Long Id, Pageable pageable);


    @Query("""
                select c from
                CarRental c 
                where c.id = :id 
            """)
    CarRental findByID(@Param("id") Long id);

}
