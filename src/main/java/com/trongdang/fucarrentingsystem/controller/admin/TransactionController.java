package com.trongdang.fucarrentingsystem.controller.admin;

import com.trongdang.fucarrentingsystem.dto.request.UpdateRentalRequest;
import com.trongdang.fucarrentingsystem.dto.response.DeleteRentalResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateRentalResponse;
import com.trongdang.fucarrentingsystem.entity.CarRental;
import com.trongdang.fucarrentingsystem.service.RentingService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/rentals")
@RequiredArgsConstructor
public class TransactionController {

    private final RentingService rentingService;

    @GetMapping("")
    @PreAuthorize("hasRole('ADMIN')")
    public String getTransactions(@RequestParam(defaultValue = "1") Long cursor, HttpSession session) {
        List<CarRental> rentals = rentingService.getCarRentals(cursor);
        long size = rentingService.countCarRentals();
        Map<String, Long> map = rentingService.getNumberOfStatus();
        session.setAttribute("size", size);
        session.setAttribute("currentCursor", cursor);
        session.setAttribute("rentals", rentals);
        session.setAttribute("map", map);
        return "admin-transactions";
    }

    @PostMapping("/update-status")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateTransactions(@ModelAttribute UpdateRentalRequest dto, HttpSession session, Model model) {

        UpdateRentalResponse response = rentingService.updateCarRental(dto);

        List<CarRental> rentals = rentingService.getCarRentals(1l);
        long size = rentingService.countCarRentals();
        Map<String, Long> map = rentingService.getNumberOfStatus();
        model.addAttribute("response", response);
        session.setAttribute("size", size);
        session.setAttribute("currentCursor", 1L);
        session.removeAttribute("rentals");
        session.setAttribute("rentals", rentals);
        session.setAttribute("map", map);
        return "admin-transactions";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTransactions(@PathVariable("id") Long id, HttpSession session, Model model) {

        DeleteRentalResponse response = rentingService.deleteCarRental(id);
        List<CarRental> rentals = rentingService.getCarRentals(1l);
        long size = rentingService.countCarRentals();
        Map<String, Long> map = rentingService.getNumberOfStatus();
        model.addAttribute("response", response);
        session.setAttribute("size", size);
        session.setAttribute("currentCursor", 1L);
        session.removeAttribute("rentals");
        session.setAttribute("rentals", rentals);
        session.setAttribute("map", map);
        return "admin-transactions";
    }
}
