package com.trongdang.fucarrentingsystem.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.trongdang.fucarrentingsystem.TestData;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.StatusCar;
import com.trongdang.fucarrentingsystem.repository.CarProducerRepository;
import com.trongdang.fucarrentingsystem.repository.CarRentingRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import com.trongdang.fucarrentingsystem.service.implement.CarServiceImpl;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CarServiceImplTest {
    @Mock
    CarRepository cars;
    @Mock
    CarProducerRepository producers;
    @Mock
    CarRentingRepository rentals;
    @Mock
    RedisTemplate<String, Object> redis;
    @Mock
    ValueOperations<String, Object> cache;
    @InjectMocks
    CarServiceImpl service;

    private final Car car = TestData.car(7L, TestData.producer(), 500_000);

    @BeforeEach
    void setUp() {
        when(redis.opsForValue()).thenReturn(cache);
    }

    @Test
    void returnsCachedCarWithoutQueryingDatabase() {
        when(cache.get("car:7")).thenReturn(car);

        assertThat(service.findById(7L)).isSameAs(car);
        verify(cars, never()).findById(anyLong());
    }

    @Test
    void loadsFromDatabaseOnceAndCachesForTenMinutes() {
        when(cars.findById(7L)).thenReturn(Optional.of(car));

        assertThat(service.findById(7L)).isSameAs(car);
        verify(cars).findById(7L);
        verify(cache).set("car:7", car, 10, TimeUnit.MINUTES);
    }

    @Test
    void missingCarIsNotCached() {
        when(cars.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L)).hasMessageContaining("Car not found");
        verify(cache, never()).set(anyString(), any(), anyLong(), any());
    }

    @Test
    void deletingCarWithRentalHistoryOnlyDeactivatesIt() {
        when(cars.findById(7L)).thenReturn(Optional.of(car));
        when(rentals.checkCarRentalByCarId(7L)).thenReturn(true);

        service.deleteCar(7L);

        assertThat(car.getStatusCar()).isEqualTo(StatusCar.INACTIVE);
        verify(redis).delete("car:7");
    }

    @Test
    void deletingCarWithoutRentalsMarksItDeleted() {
        when(cars.findById(7L)).thenReturn(Optional.of(car));
        when(rentals.checkCarRentalByCarId(7L)).thenReturn(false);

        service.deleteCar(7L);

        assertThat(car.getStatusCar()).isEqualTo(StatusCar.DELETED);
        verify(redis).delete("car:7");
    }
}
