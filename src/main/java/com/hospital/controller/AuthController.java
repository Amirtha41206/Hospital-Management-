package com.hospital.controller;

import com.hospital.model.User;
import com.hospital.service.AuthService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "");
        String email = body.getOrDefault("email", "");
        String password = body.getOrDefault("password", "");
        String fullName = body.getOrDefault("fullName", "");
        String phone = body.get("phone");
        String address = body.get("address");
        User user = authService.registerPatient(username, email, password, fullName, phone, address);
        return ResponseEntity.ok(Map.of("id", user.getId(), "username", user.getUsername()));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(Map.of("username", authentication.getName()));
    }
}

