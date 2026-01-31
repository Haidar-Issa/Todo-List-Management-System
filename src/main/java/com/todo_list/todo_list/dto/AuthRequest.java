package com.todo_list.todo_list.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthRequest {
    @NotBlank(message = "email is required")
    @Column(nullable = false)
    private String email;

    @NotBlank(message = "password is required")
    @Column(nullable = false)
    private String password;
}
