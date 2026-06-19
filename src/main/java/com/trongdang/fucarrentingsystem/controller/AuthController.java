package com.trongdang.fucarrentingsystem.controller;

import com.trongdang.fucarrentingsystem.dto.request.RegisterAccountRequestDTO;
import com.trongdang.fucarrentingsystem.dto.response.RegisterAccountResponseDTO;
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
    public String register(@ModelAttribute RegisterAccountRequestDTO dto, Model model) {
        RegisterAccountResponseDTO registerAccountResponseDTO = authService.registerAccount(dto);
        model.addAttribute("registerAccountResponseDTO", registerAccountResponseDTO);
        return "register";
    }


}
