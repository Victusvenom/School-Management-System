package com.example.controller;
import com.example.dto.AuthRequest;
import com.example.entity.User;
import com.example.service.AuthService;
import com.example.config.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    // ------------------ Register ------------------
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody AuthRequest request) {
        Map<String, Object> response = new HashMap<>();

        // Prevent registering as ADMIN
        if (request.getRoles() != null && request.getRoles().stream().anyMatch(r -> r.equalsIgnoreCase("ADMIN"))) {
            response.put("status", "HaramJada");
            response.put("message", "Cannot register as ADMIN");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        // Default role assignment if none provided
        if (request.getRoles() == null || request.getRoles().isEmpty()) {
            List<String> defaultRoles = new ArrayList<>();
            defaultRoles.add("STUDENT");
            request.setRoles(defaultRoles);
        }

        try {
            User user = authService.register(request);

            response.put("status", "success");
            response.put("message", "User registered successfully!");
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("roles", user.getRoles().stream().map(r -> r.getName()).toList());

            return ResponseEntity.ok(response);

        } catch (RuntimeException ex) {
            response.put("status", "error");
            response.put("message", ex.getMessage()); // Username or Email already exists
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    // ------------------ Login ------------------
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody AuthRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = authService.login(request.getUsername(), request.getPassword());

            // Generate JWT token
            String token = jwtUtil.generateToken(user);

            response.put("status", "success");
            response.put("message", "Login successful!");
            response.put("username", user.getUsername());
            response.put("roles", user.getRoles().stream().map(r -> r.getName()).toList());
            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (RuntimeException ex) {
            response.put("status", "BokaChoda");
            response.put("message", ex.getMessage()); // Invalid username or password
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}
