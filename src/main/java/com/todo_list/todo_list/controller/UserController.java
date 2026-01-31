package com.todo_list.todo_list.controller;

import com.todo_list.todo_list.dto.ApiResponse;
import com.todo_list.todo_list.dto.UserRequest;
import com.todo_list.todo_list.dto.UserResponse;
import com.todo_list.todo_list.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/invite")
    public ResponseEntity<ApiResponse<UserResponse>> inviteUser(@Valid @RequestBody UserRequest userRequest) {
        UserResponse response = userService.inviteUser(userRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "User invited successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest userRequest) {
        UserResponse user = userService.updateUser(id, userRequest);
        return ResponseEntity.ok(ApiResponse.success(user, "User updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
    }

    @GetMapping("/guests")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getGuests() {
        List<UserResponse> user = userService.getGuests();
        return ResponseEntity.ok(ApiResponse.success(user, "Users retrieved successfully"));
    }
}
