package com.todo_list.todo_list.service;

import com.todo_list.todo_list.dto.AuthRequest;
import com.todo_list.todo_list.dto.AuthResponse;
import com.todo_list.todo_list.exception.ResourceNotFoundException;
import com.todo_list.todo_list.model.User;
import com.todo_list.todo_list.repository.UserRepository;
import com.todo_list.todo_list.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse authenticate(AuthRequest request) {
        log.info("🔐 Attempting authentication for user: {}", request.getEmail());

        try {
            boolean userExists = userRepository.existsByEmail(request.getEmail());
            log.info("👤 User exists in system: {}", userExists);

            if (!userExists) {
                throw new ResourceNotFoundException("User not found");
            }

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found after authentication"));

            log.info("✅ User authenticated successfully: {} - {}", user.getEmail(), user.getRole());

            String jwtToken = jwtService.generateToken(
                    new org.springframework.security.core.userdetails.User(
                            user.getEmail(),
                            user.getPassword(),
                            authentication.getAuthorities()
                    )
            );

            log.info("🔑 JWT Token generated successfully, length: {}", jwtToken.length());

            return new AuthResponse(jwtToken, user);

        } catch (Exception e) {
            log.error("❌ Authentication failed: {}", e.getMessage());
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }

        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public boolean isOwner() {
        User currentUser = getCurrentUser();
        return currentUser.getRole() == User.Role.OWNER;
    }
}