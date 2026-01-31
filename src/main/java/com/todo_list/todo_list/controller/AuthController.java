package com.todo_list.todo_list.controller;

import com.todo_list.todo_list.dto.ApiResponse;
import com.todo_list.todo_list.dto.AuthRequest;
import com.todo_list.todo_list.dto.AuthResponse;
import com.todo_list.todo_list.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
       try {
           AuthResponse authResponse = authService.authenticate(request);
           return ResponseEntity.ok(ApiResponse.success(authResponse, "Login successful"));
       }catch (Exception e){
           return ResponseEntity.badRequest()
                   .body(ApiResponse.error("Login failed: " + e.getMessage(), org.springframework.http.HttpStatus.BAD_REQUEST));
       }
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Object>> getCurrentUser() {
        // سيتم إضافة هذا لاحقاً
        return ResponseEntity.ok(ApiResponse.success(null, "Current user endpoint"));
    }
    @GetMapping("/test")
    public ResponseEntity<ApiResponse<String>> test() {
        return ResponseEntity.ok(ApiResponse.success("Auth endpoint is working!", "Test successful"));
    }
}
