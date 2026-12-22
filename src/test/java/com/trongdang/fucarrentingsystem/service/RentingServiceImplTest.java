package com.trongdang.fucarrentingsystem.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.trongdang.fucarrentingsystem.TestData;
import com.trongdang.fucarrentingsystem.dto.request.RentingRequest;
import com.trongdang.fucarrentingsystem.dto.response.RentingResponse;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarRental;
import com.trongdang.fucarrentingsystem.entity.StatusRental;
import com.trongdang.fucarrentingsystem.repository.CarRentingRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import com.trongdang.fucarrentingsystem.service.implement.RentingServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RentingServiceImplTest {
    private static final LocalDate TODAY = LocalDate.now();

    @Mock
    CarRentingRepository rentals;
    @Mock
    CustomerRepository customers;
    @Mock
    CarRepository cars;
    @InjectMocks
    RentingServiceImpl service;

    private final Car car = TestData.car(7L, TestData.producer(), 500_000);

    @Test
    void priceIsDailyRateTimesNumberOfDays() {
        givenCarAndCustomerExist();

        RentingResponse response = service.createCarRental(request(TODAY.plusDays(1), TODAY.plusDays(4)));

        assertThat(response.getStatus()).isEqualTo("Car Rental Created!");
        CarRental saved = savedRental();
        assertThat(saved.getRentPrice()).isEqualByComparingTo(BigDecimal.valueOf(1_500_000));
        assertThat(saved.getStatusRental()).isEqualTo(StatusRental.CONFIRMED);
    }

    /** Regression: getDayOfYear() differences made this rental cost a negative amount. */
    @Test
    void priceIsCorrectAcrossNewYear() {
        givenCarAndCustomerExist();
        LocalDate dec30 = LocalDate.of(TODAY.getYear() + 1, 12, 30);

        service.createCarRental(request(dec30, dec30.plusDays(3)));

        assertThat(savedRental().getRentPrice()).isEqualByComparingTo(BigDecimal.valueOf(1_500_000));
    }

    @Test
    void rejectsStartDateInThePast() {
        RentingResponse response = service.createCarRental(request(TODAY.minusDays(1), TODAY.plusDays(2)));

        assertThat(response.getStatus()).isEqualTo("Start Date Not Valid!");
        verifyNoInteractions(rentals);
    }

    @Test
    void rejectsEndDateNotAfterStartDate() {
        assertThat(service.createCarRental(request(TODAY.plusDays(3), TODAY.plusDays(3))).getStatus())
                .isEqualTo("End Date must be after Start Date!");
        assertThat(service.createCarRental(request(TODAY.plusDays(3), TODAY.plusDays(1))).getStatus())
                .isEqualTo("End Date must be after Start Date!");
        verifyNoInteractions(rentals);
    }

    @Test
    void rejectsMissingDates() {
        assertThat(service.createCarRental(request(null, TODAY.plusDays(1))).getStatus())
                .isEqualTo("Start Date and End Date are required!");
        verifyNoInteractions(rentals);
    }

    @Test
    void rejectsCarAlreadyBookedForThoseDates() {
        givenCarAndCustomerExist();
        LocalDate start = TODAY.plusDays(1);
        LocalDate end = TODAY.plusDays(4);
        when(rentals.isCarBooked(7L, start, end)).thenReturn(true);

        RentingResponse response = service.createCarRental(request(start, end));

        assertThat(response.getStatus()).isEqualTo("Car is already booked for these dates!");
        verify(rentals, never()).save(any());
    }

    private void givenCarAndCustomerExist() {
        when(customers.findById(1L)).thenReturn(Optional.of(TestData.customer(1L)));
        when(cars.findById(7L)).thenReturn(Optional.of(car));
    }

    private CarRental savedRental() {
        ArgumentCaptor<CarRental> captor = ArgumentCaptor.forClass(CarRental.class);
        verify(rentals).save(captor.capture());
        return captor.getValue();
    }

    private static RentingRequest request(LocalDate start, LocalDate end) {
        return RentingRequest.builder().customerId(1L).carId(7L).startDate(start).endDate(end).build();
    }
}
