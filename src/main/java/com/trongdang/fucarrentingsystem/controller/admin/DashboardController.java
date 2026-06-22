package com.trongdang.fucarrentingsystem.controller.admin;

import com.trongdang.fucarrentingsystem.service.AdminDashboardService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class DashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public String getStatic( HttpSession session, Model model) {
        Map<String, BigDecimal> map = adminDashboardService.getAdminDashboard();
        session.setAttribute("statics", map);
        model.addAttribute("statics", map);
        return "admin-dashboard";
    }
}
