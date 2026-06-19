package com.trongdang.fucarrentingsystem.controller;

import com.trongdang.fucarrentingsystem.dto.request.RegisterAccountRequestDTO;
import com.trongdang.fucarrentingsystem.dto.response.CustomerPageResponseDTO;
import com.trongdang.fucarrentingsystem.dto.response.RegisterAccountResponseDTO;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.service.AdminDashboardService;
import com.trongdang.fucarrentingsystem.service.AuthService;
import com.trongdang.fucarrentingsystem.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;
    private final CustomerService customerService;
    private AuthService authService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public String getStatic(HttpSession session, Model model) {
        Map<String, BigDecimal> map = adminDashboardService.getAdminDashboard();
        session.setAttribute("statics", map);
        model.addAttribute("statics", map);
        return "admin-dashboard";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/customers")
    public String getCustomer(@RequestParam(defaultValue = "1") Long cursor,
                              Model model) {
        long size = customerService.countCustomers();
        model.addAttribute("size", size);
        model.addAttribute("currentCursor", cursor);
        List<CustomerPageResponseDTO> customers = customerService.getCustomersByCursor(cursor);
        model.addAttribute("customers", customers);
        return "admin-customers";
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminRegister(@ModelAttribute RegisterAccountRequestDTO dto, Model model) {
        RegisterAccountResponseDTO registerAccountResponseDTO = authService.registerAccount(dto);
        model.addAttribute("registerAccountResponseDTO", registerAccountResponseDTO);
        return "admin-customers";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/cars")
    public String getCars(Model model) {
        return null;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/rentals")
    public String getRentals(Model model) {
        return null;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/reports")
    public String getReports(Model model) {
        return null;
    }
}
