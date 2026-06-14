package com.trongdang.fucarrentingsystem.controller;

import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarProducer;
import com.trongdang.fucarrentingsystem.service.HomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    @GetMapping("/")
    public String getCars(Model model) {
        List<Car> cars = homeService.getCars();
        List<CarProducer> carProducers = homeService.getCarProducers();
        model.addAttribute("cars", cars);
        model.addAttribute("carProducers", carProducers);
        return "home";
    }

}
