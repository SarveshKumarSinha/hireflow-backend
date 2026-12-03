package com.hireflow.hireflow_backend.service;

import com.hireflow.hireflow_backend.dto.AuthResponse;
import com.hireflow.hireflow_backend.dto.LoginRequest;
import com.hireflow.hireflow_backend.entity.User;
import com.hireflow.hireflow_backend.exception.BadRequestException;
import com.hireflow.hireflow_backend.exception.DuplicateResourceException;
import com.hireflow.hireflow_backend.exception.ResourceNotFoundException;
import com.hireflow.hireflow_backend.repository.UserRepository;
import com.hireflow.hireflow_backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + user.getEmail());
        }
        // Automatically hashes & salts the password using BCrypt
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public AuthResponse loginUser(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        // Verifies raw login password against the BCrypt hash stored in MySQL
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, user.getEmail(), user.getRole());
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
