package com.platform.interviewprep.controllers;

import com.platform.interviewprep.dtos.AuthResponse;
import com.platform.interviewprep.dtos.LoginRequest;
import com.platform.interviewprep.dtos.RegisterRequest;
import com.platform.interviewprep.entities.Role;
import com.platform.interviewprep.entities.User;
import com.platform.interviewprep.repositories.UserRepository;
import com.platform.interviewprep.security.JwtTokenProvider;
import com.platform.interviewprep.security.UserDetailsImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import com.platform.interviewprep.services.JobDescriptionService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private JobDescriptionService jobDescriptionService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Email is already in use!"));
        }

        User user = User.builder()
                .name(registerRequest.getName())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .role(Role.ROLE_USER)
                .build();

        User savedUser = userRepository.save(user);

        // Seed default job descriptions so matching/roadmap/mock interview work immediately
        seedDefaultJobDescriptions(savedUser);

        return ResponseEntity.ok(Map.of("message", "User registered successfully!"));
    }

    private void seedDefaultJobDescriptions(User user) {
        try {
            jobDescriptionService.createJobDescription(
                "Java Software Engineer",
                "Google",
                "We are looking for a Software Engineer with expertise in Java, Spring Boot, and PostgreSQL to design and scale cloud services.",
                user
            );
            jobDescriptionService.createJobDescription(
                "React Frontend Developer",
                "Meta",
                "Join our frontend team. Requirements: 2+ years of experience with React, JavaScript, modern CSS, and responsive design integrations.",
                user
            );
        } catch (Exception e) {
            // Ignore seeding errors
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        return ResponseEntity.ok(AuthResponse.builder()
                .token(jwt)
                .id(userDetails.getId())
                .name(userDetails.getName())
                .email(userDetails.getEmail())
                .role(userDetails.getAuthorities().iterator().next().getAuthority())
                .build());
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        if (!userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Email not found!"));
        }
        return ResponseEntity.ok(Map.of("message", "Reset link simulated & sent successfully to: " + email));
    }
}
