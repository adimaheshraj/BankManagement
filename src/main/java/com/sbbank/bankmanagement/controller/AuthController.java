package com.sbbank.bankmanagement.controller;

import com.sbbank.bankmanagement.dto.LoginRequest;
import com.sbbank.bankmanagement.dto.RegisterRequest;
import com.sbbank.bankmanagement.model.Admin;
import com.sbbank.bankmanagement.model.User;
import com.sbbank.bankmanagement.repository.AdminRepository;
import com.sbbank.bankmanagement.repository.UserRepository;
import com.sbbank.bankmanagement.service.AuthService;
import com.sbbank.bankmanagement.util.JwtUtil;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            String msg = authService.registerUser(request);
            return ResponseEntity.ok().body(Map.of("message", msg));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Try user login first
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                String token = authService.loginUser(request);
                String role = userRepository.findByEmail(request.getEmail()).get().getRole();
                Map<String, String> resp = new HashMap<>();
                resp.put("token", token);
                resp.put("role", role);
                return ResponseEntity.ok().body(resp);
            }

            // Try admin
            if (adminRepository.findByEmail(request.getEmail()).isPresent()) {
                String token = authService.loginAdmin(request);
                String role = adminRepository.findByEmail(request.getEmail()).get().getRole();
                Map<String, String> resp = new HashMap<>();
                resp.put("token", token);
                resp.put("role", role);
                return ResponseEntity.ok().body(resp);
            }

            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }
}
