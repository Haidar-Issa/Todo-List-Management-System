package com.todo_list.todo_list.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    @GetMapping("/public")
    public ResponseEntity<Map<String, String>> publicEndpoint() {
        return ResponseEntity.ok(Map.of(
                "message", "This is a public endpoint - accessible without authentication",
                "status", "success",
                "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }

    @GetMapping("/secure")
    public ResponseEntity<Map<String, String>> secureEndpoint() {
        return ResponseEntity.ok(Map.of(
                "message", "This is a secure endpoint - requires authentication",
                "status", "success",
                "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }

    @GetMapping("/admin")
    public ResponseEntity<Map<String, String>> adminEndpoint() {
        return ResponseEntity.ok(Map.of(
                "message", "This is an admin endpoint - requires OWNER role",
                "status", "success",
                "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }
}