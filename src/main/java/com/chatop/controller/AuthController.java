package com.chatop.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;

import com.chatop.dto.auth.AuthResponse;
import com.chatop.dto.auth.LoginRequest;
import com.chatop.dto.auth.RegisterRequest;
import com.chatop.dto.auth.UserResponse;
import com.chatop.entity.User;

import com.chatop.service.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
public class AuthController {

    private final AuthService authService;

    @PostMapping("/auth/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/auth/me")
    @SecurityRequirement(name = "bearerAuth")
    public UserResponse me(@AuthenticationPrincipal User user) {
        return UserResponse.from(user);
    }
    
}