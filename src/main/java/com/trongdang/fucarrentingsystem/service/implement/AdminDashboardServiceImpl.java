package com.trongdang.fucarrentingsystem.service.implement;

import com.trongdang.fucarrentingsystem.repository.CarRentingRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import com.trongdang.fucarrentingsystem.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final CarRentingRepository carRentingRepository;

    @Override
    public Map<String, BigDecimal> getAdminDashboard() {
        Map<String, BigDecimal> map = new HashMap<>();
        LocalDate startDate = YearMonth.now().atDay(1);
        LocalDate endDate = YearMonth.now().atEndOfMonth();
        map.put("numberOfCars", BigDecimal.valueOf(carRepository.getNumberOfCars()));
        map.put("numberOfCustomers", BigDecimal.valueOf(customerRepository.getNumberOfCustomer()));
        map.put("numberOfTransactions", BigDecimal.valueOf(carRentingRepository.getNumberOfTransactions()));
        map.put("totalRevenue", carRentingRepository.getTotalRevenueInMonth(startDate, endDate));
        return map;
    }
}
