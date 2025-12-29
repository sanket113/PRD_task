package com.example.rbac.controller;

import com.example.rbac.dto.LoginRequestDto;
import com.example.rbac.dto.LoginResponseDto;
import com.example.rbac.dto.RegisterRequestDto;
import com.example.rbac.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequestDto request) {

        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User registered successfully");
    }

    @PostMapping("/login")
    public LoginResponseDto login(@RequestBody LoginRequestDto request) {
        return authService.login(request);
    }

    @PostMapping("/super-admin-login")
    public LoginResponseDto superAdminLogin(@RequestBody LoginRequestDto request) {
        return authService.superAdminLogin(request);
    }
}
