package com.trongdang.fucarrentingsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;


@Entity
@Table
@Getter
@Setter
public class CarProducer implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long producerId;

    @Column(name = "producer_name", nullable = false)
    private String producerName;

    @Column(name = "address", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String address;

    @Column(name = "country", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String country;

    @OneToMany(mappedBy = "carProducer"
            , cascade = CascadeType.ALL
            , orphanRemoval = true
            , fetch = FetchType.EAGER)
    private Set<Car> cars = new HashSet<>();

    public String getCountryAndAmount() {
        return country + " " + cars.size();
    }
}
