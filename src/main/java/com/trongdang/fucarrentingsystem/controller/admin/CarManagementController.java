package com.trongdang.fucarrentingsystem.controller.admin;

import com.trongdang.fucarrentingsystem.dto.request.AddCarRequest;
import com.trongdang.fucarrentingsystem.dto.request.UpdateCarRequest;
import com.trongdang.fucarrentingsystem.dto.response.AddCarResponse;
import com.trongdang.fucarrentingsystem.dto.response.CarPageResponse;
import com.trongdang.fucarrentingsystem.dto.response.DeleteCarResponse;
import com.trongdang.fucarrentingsystem.dto.response.UpdateCarResponse;
import com.trongdang.fucarrentingsystem.entity.CarProducer;
import com.trongdang.fucarrentingsystem.service.CarService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@AllArgsConstructor
@RequestMapping("/admin/cars")
public class CarManagementController {

    private final CarService carService;


    @GetMapping("")
    @PreAuthorize("hasRole('ADMIN')")
    public String getCars(@RequestParam(defaultValue = "1") Long cursor, HttpSession session, Model model) {
        List<CarPageResponse> cars = carService.findByCursor(cursor);
        long size = carService.countCars();
        List<CarProducer> carProducers = carService.findCarProducers();
        session.setAttribute("producers", carProducers);
        session.setAttribute("size", size);
        session.setAttribute("currentCursor", cursor);
        session.setAttribute("cars", cars);
        return "admin-cars";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String addCars(Model model, @ModelAttribute AddCarRequest dto, HttpSession session) {
        AddCarResponse response = carService.addCar(dto);
        session.removeAttribute("cars");
        List<CarPageResponse> cars = carService.findByCursor(1L);
        session.setAttribute("cars", cars);
        model.addAttribute("response", response);
        return "admin-cars";
    }

    @PostMapping("/update")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateCars(Model model, @ModelAttribute UpdateCarRequest dto, HttpSession session) {
        UpdateCarResponse response = carService.updateCar(dto);
        session.removeAttribute("cars");
        List<CarPageResponse> cars = carService.findByCursor(1L);
        session.setAttribute("cars", cars);
        model.addAttribute("response", response);
        return "admin-cars";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteCars(@PathVariable Long id, Model model, HttpSession session) {
        DeleteCarResponse response = carService.deleteCar(id);
        session.removeAttribute("cars");
        List<CarPageResponse> cars = carService.findByCursor(1L);
        session.setAttribute("cars", cars);
        model.addAttribute("response", response);
        return "admin-cars";
    }

}
