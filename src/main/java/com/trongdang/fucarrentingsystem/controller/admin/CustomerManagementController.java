package com.trongdang.fucarrentingsystem.controller.admin;

import com.trongdang.fucarrentingsystem.dto.request.RegisterAccountRequest;
import com.trongdang.fucarrentingsystem.dto.request.UpdateAccountRequest;
import com.trongdang.fucarrentingsystem.dto.response.CustomerPageResponse;
import com.trongdang.fucarrentingsystem.dto.response.RegisterAccountResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateAccountResponse;
import com.trongdang.fucarrentingsystem.service.AuthService;
import com.trongdang.fucarrentingsystem.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/customers")
@AllArgsConstructor
public class CustomerManagementController {

    private final CustomerService customerService;
    private final AuthService authService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/")
    public String getCustomer(@RequestParam(defaultValue = "1") Long cursor, Model model, HttpSession session) {
        long size = customerService.countCustomers();
        session.setAttribute("size", size);
        session.setAttribute("currentCursor", cursor);
        List<CustomerPageResponse> customers = customerService.getCustomersByCursor(cursor);
        session.setAttribute("customers", customers);
        return "admin-customers";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminRegisterCustomer(@ModelAttribute RegisterAccountRequest dto, Model model) {
        dto.setPassword(dto.getPhone());
        RegisterAccountResponse response = authService.registerAccount(dto);
        model.addAttribute("response", response);
        return "admin-customers";
    }

    @PostMapping("/update")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminUpdateCustomer(@ModelAttribute UpdateAccountRequest dto, Model model) {
        UpdateAccountResponse response = authService.updateAccount(dto);
        model.addAttribute("response", response);
        return "admin-customers";
    }

    @GetMapping("/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminDeleteCustomer(@RequestParam String email, HttpSession session) {
        authService.deleteCustomer(email);
        session.removeAttribute("customers");
        // Update list customer after delete customer
        List<CustomerPageResponse> customers = customerService.getCustomersByCursor(1L);
        session.setAttribute("customers", customers);
        return "admin-customers";
    }
}
