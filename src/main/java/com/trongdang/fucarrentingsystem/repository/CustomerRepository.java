package com.trongdang.fucarrentingsystem.repository;

import com.trongdang.fucarrentingsystem.entity.Customer;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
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
                select count(c) > 0
                from Customer c
                where c.email = :email
            """)
    boolean checkCustomerByEmail(@Param("email") String email);

    @Query("""
                select c
                from Customer c
                left join fetch c.carRentals
                where c.customerId = :id
            """)
    Optional<Customer> findByIdWithRentals(Long id);

    @Query("""
            select count(c)
            from Customer c
            where c.isActive = true 
            """)
    long getNumberOfCustomer();


    @Query("""
                select c 
                from Customer c 
                where c.customerId < :id and c.isActive = true
                order by c.customerId desc 
            """)
    List<Customer> findListCustomerPageByCursor(@Param("id") Long id, Pageable pageable);


}
