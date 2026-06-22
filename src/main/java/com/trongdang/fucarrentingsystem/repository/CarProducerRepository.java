package com.trongdang.fucarrentingsystem.repository;

import com.trongdang.fucarrentingsystem.entity.CarProducer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CarProducerRepository extends JpaRepository<CarProducer, Long> {

    @Query("""
            select c
                from CarProducer c
                    where c.producerId = :id
            """)
    CarProducer findByID(@Param("id") Long id);

}
