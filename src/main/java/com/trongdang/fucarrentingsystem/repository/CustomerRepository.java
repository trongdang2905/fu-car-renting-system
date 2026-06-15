package com.trongdang.fucarrentingsystem.repository;

import com.trongdang.fucarrentingsystem.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("""
                select c
                from Customer c
                left join fetch c.carRentals
                where c.email = :email
            """)
    Customer findByEmail(String email);

    @Query("""
                select c
                from Customer c
                left join fetch c.carRentals
                where c.customerId = :id
            """)
    Optional<Customer> findByIdWithRentals(Long id);
}
