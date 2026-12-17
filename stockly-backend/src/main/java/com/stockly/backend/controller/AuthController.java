package com.stockly.backend.controller;

import com.stockly.backend.dto.AuthResponse;
import com.stockly.backend.dto.LoginRequest;
import com.stockly.backend.dto.RegisterRequest;
import com.stockly.backend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API controller handling Stockly user registration and login.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registerUser(@RequestBody RegisterRequest payload) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(payload));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginUser(@RequestBody LoginRequest payload) {
        return ResponseEntity.ok(service.login(payload));
    }
}
