package com.trongdang.fucarrentingsystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Set;

@Entity
@Table(name = "customer")
@Getter
@Setter
@ToString(exclude = "account")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;

    @Column(name = "customer_name", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String customerName;

    @Column(name = "mobile", nullable = false)
    private String mobile;

    @Column(name = "birthday", nullable = false)
    private LocalDate birthday;

    @Column(name = "identity_card", nullable = false)
    private String identityCard;

    @Column(name = "license_number", nullable = false)
    private String licenseNumber;

    @Column(name = "license_date", nullable = false)
    private LocalDate licenseDate;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id")
    private Account account;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "customer")
    private Set<CarRental> carRentals;

    @Column(name = "is_active")
    @Builder.Default // without this, Customer.builder() saved every new customer as inactive
    private boolean isActive = true;

    // Lombok does not generate isActive() because getActive() (active rental count) already exists.
    public boolean isAccountActive() {
        return isActive;
    }

    public int getSize() {
        return carRentals.size();
    }

    public long getCompleted() {
        return carRentals.stream()
                .filter(r -> r.getStatusRental() == StatusRental.COMPLETED).count();
    }

    public long getActive() {
        return carRentals.stream()
                .filter(r -> r.getStatusRental() == StatusRental.ACTIVE).count();
    }

    public double getTotalMoney() {
        return carRentals.stream()
                .mapToDouble(r -> r.getRentPrice().doubleValue()).sum();
    }
}
