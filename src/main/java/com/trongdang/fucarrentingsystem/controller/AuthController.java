package com.trongdang.fucarrentingsystem.controller;

import com.trongdang.fucarrentingsystem.dto.request.RegisterAccountRequest;
import com.trongdang.fucarrentingsystem.dto.response.RegisterAccountResponse;
import com.trongdang.fucarrentingsystem.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute RegisterAccountRequest dto, Model model) {
        RegisterAccountResponse registerAccountResponse = authService.registerAccount(dto);
        model.addAttribute("registerAccountResponseDTO", registerAccountResponse);
        return "register";
    }


}
