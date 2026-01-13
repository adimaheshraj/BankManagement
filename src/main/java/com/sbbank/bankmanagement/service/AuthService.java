package com.sbbank.bankmanagement.service;

import com.sbbank.bankmanagement.dto.LoginRequest;
import com.sbbank.bankmanagement.dto.RegisterRequest;
import com.sbbank.bankmanagement.model.Admin;
import com.sbbank.bankmanagement.model.User;
import com.sbbank.bankmanagement.repository.AdminRepository;
import com.sbbank.bankmanagement.repository.UserRepository;
import com.sbbank.bankmanagement.util.JwtUtil;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private JwtUtil jwtUtil;

    public String registerUser(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
        user.setAccountId(UUID.randomUUID().toString());
        userRepository.save(user);
        return "User registered successfully";
    }

    public String loginUser(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isPresent() && BCrypt.checkpw(request.getPassword(), userOpt.get().getPassword())) {
            return jwtUtil.generateToken(userOpt.get().getEmail(), userOpt.get().getRole());
        }
        throw new RuntimeException("Invalid credentials");
    }

    public String loginAdmin(LoginRequest request) {
        Optional<Admin> adminOpt = adminRepository.findByEmail(request.getEmail());
        if (adminOpt.isPresent() && BCrypt.checkpw(request.getPassword(), adminOpt.get().getPassword())) {
            return jwtUtil.generateToken(adminOpt.get().getEmail(), adminOpt.get().getRole());
        }
        throw new RuntimeException("Invalid credentials");
    }
}
