package com.trongdang.fucarrentingsystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Entity
@Table(name = "car")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Car implements Serializable, Comparable<Car> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long carId;

    @Column(name = "car_name", nullable = false)
    private String carName;

    @Column(name = "car_model_year", nullable = false)
    private int carModelYear;

    @Column(name = "color", nullable = false, columnDefinition = "NVARCHAR(50)")
    private String color;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "description", nullable = false, columnDefinition = "NVARCHAR(1000)")
    private String description;

    @Column(name = "import_date", nullable = false)
    private LocalDate importDate;

    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "producer_id", nullable = false)
    private CarProducer carProducer;

    @Enumerated(EnumType.STRING)
    @Column(name = "car_type")
    private CarType carType;

    @Column(name = "rent_price", nullable = false)
    private BigDecimal rentPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusCar statusCar;

    @OneToMany(mappedBy = "car"
            , fetch = FetchType.EAGER
            , cascade = CascadeType.ALL
            , orphanRemoval = true)
    private Set<Review> reviews;

    @OneToMany(
            mappedBy = "car",
            fetch = FetchType.EAGER,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<CarImage> images = new ArrayList<>();

    public double getAverage() {
        int sum = 0;
        for (Review review : reviews) {
            sum += review.getReviewStar();
        }

        return sum * (1.0) / reviews.size();
    }

    public String formatVNDText() {
        Locale VIETNAM_LOCALE = new Locale("vi", "VN");
        if (rentPrice == null) return "0 VNĐ";
        NumberFormat formatter = NumberFormat.getNumberInstance(VIETNAM_LOCALE);
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        return formatter.format(rentPrice) + " VNĐ";
    }

    @Override
    public int compareTo(Car o) {
        return this.getCarId().compareTo(o.getCarId());
    }
}
