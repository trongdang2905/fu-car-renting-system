package com.trongdang.fucarrentingsystem.controller;

import com.trongdang.fucarrentingsystem.dto.request.RegisterAccountRequest;
import com.trongdang.fucarrentingsystem.dto.request.UpdateAccountRequest;
import com.trongdang.fucarrentingsystem.dto.response.CustomerPageResponse;
import com.trongdang.fucarrentingsystem.dto.response.RegisterAccountResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateAccountResponse;
import com.trongdang.fucarrentingsystem.service.AdminDashboardService;
import com.trongdang.fucarrentingsystem.service.AuthService;
import com.trongdang.fucarrentingsystem.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;
    private final CustomerService customerService;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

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
                              Model model, HttpSession session) {
        long size = customerService.countCustomers();
        session.setAttribute("size", size);
        session.setAttribute("currentCursor", cursor);
        List<CustomerPageResponse> customers = customerService.getCustomersByCursor(cursor);
        session.setAttribute("customers", customers);
        return "admin-customers";
    }

    @PostMapping("/customers/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminRegisterCustomer(@ModelAttribute RegisterAccountRequest dto, Model model) {
        dto.setPassword(dto.getPhone());
        RegisterAccountResponse response = authService.registerAccount(dto);
        model.addAttribute("response", response);
        return "admin-customers";
    }

    @PostMapping("/customers/update")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminUpdateCustomer(@ModelAttribute UpdateAccountRequest dto, Model model) {
        UpdateAccountResponse response = authService.updateAccount(dto);
        model.addAttribute("response", response);
        return "admin-customers";
    }

    @GetMapping("/customers/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminDeleteCustomer(@RequestParam String email, HttpSession session) {
        authService.deleteCustomer(email);
        session.removeAttribute("customers");
        // Update list customer after delete customer
        List<CustomerPageResponse> customers = customerService.getCustomersByCursor(1L);
        session.setAttribute("customers", customers);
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
