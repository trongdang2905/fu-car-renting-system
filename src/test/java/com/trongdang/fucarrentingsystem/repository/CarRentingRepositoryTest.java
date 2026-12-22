package com.trongdang.fucarrentingsystem.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.trongdang.fucarrentingsystem.TestData;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarRental;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.entity.StatusRental;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.support.NoOpCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ActiveProfiles;

/** Runs the real JPQL against an in-memory database. */
@DataJpaTest
@ActiveProfiles("test")
class CarRentingRepositoryTest {
    /** The app enables caching; this slice test has no Redis, so give it a no-op cache. */
    @TestConfiguration
    static class NoCache {
        @Bean
        CacheManager cacheManager() {
            return new NoOpCacheManager();
        }
    }

    private static final LocalDate JUNE_10 = LocalDate.of(2030, 6, 10);
    private static final LocalDate JUNE_15 = LocalDate.of(2030, 6, 15);

    @Autowired
    TestEntityManager em;
    @Autowired
    CarRentingRepository rentals;

    private Car car;
    private Car otherCar;
    private Customer customer;

    @BeforeEach
    void setUp() {
        var producer = em.persist(TestData.producer());
        car = em.persist(TestData.car(null, producer, 500_000));
        otherCar = em.persist(TestData.car(null, producer, 500_000));
        customer = em.persist(TestData.customer(null));
        rent(car, JUNE_10, JUNE_15, StatusRental.CONFIRMED);
    }

    @Test
    void overlappingDatesAreBooked() {
        assertThat(rentals.isCarBooked(car.getCarId(), JUNE_10, JUNE_15)).isTrue();
        assertThat(rentals.isCarBooked(car.getCarId(), JUNE_10.minusDays(2), JUNE_10.plusDays(1))).isTrue();
        assertThat(rentals.isCarBooked(car.getCarId(), JUNE_10.plusDays(1), JUNE_10.plusDays(2))).isTrue();
        assertThat(rentals.isCarBooked(car.getCarId(), JUNE_10.minusDays(5), JUNE_15.plusDays(5))).isTrue();
    }

    @Test
    void backToBackRentalsDoNotOverlap() {
        assertThat(rentals.isCarBooked(car.getCarId(), JUNE_15, JUNE_15.plusDays(3))).isFalse();
        assertThat(rentals.isCarBooked(car.getCarId(), JUNE_10.minusDays(3), JUNE_10)).isFalse();
    }

    @Test
    void otherCarsAreNotAffected() {
        assertThat(rentals.isCarBooked(otherCar.getCarId(), JUNE_10, JUNE_15)).isFalse();
    }

    @Test
    void cancelledAndDeletedRentalsFreeTheCar() {
        Car freed = em.persist(TestData.car(null, car.getCarProducer(), 500_000));
        rent(freed, JUNE_10, JUNE_15, StatusRental.CANCELLED);
        rent(freed, JUNE_10, JUNE_15, StatusRental.DELETED);

        assertThat(rentals.isCarBooked(freed.getCarId(), JUNE_10, JUNE_15)).isFalse();
    }

    private void rent(Car rentedCar, LocalDate from, LocalDate to, StatusRental status) {
        em.persist(CarRental.builder()
                .car(rentedCar)
                .customer(customer)
                .pickupDate(from)
                .returnDate(to)
                .rentPrice(BigDecimal.valueOf(2_500_000))
                .statusRental(status)
                .build());
        em.flush();
    }
}
