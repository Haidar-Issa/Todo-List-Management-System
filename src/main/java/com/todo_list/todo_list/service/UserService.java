package com.todo_list.todo_list.service;

import com.todo_list.todo_list.dto.UserRequest;
import com.todo_list.todo_list.dto.UserResponse;
import com.todo_list.todo_list.exception.AccessDeniedException;
import com.todo_list.todo_list.exception.ResourceNotFoundException;
import com.todo_list.todo_list.model.User;
import com.todo_list.todo_list.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    private boolean hasAccess(User currentUser, Long targetUserId) {
        return currentUser.getRole() == User.Role.OWNER ||
                Objects.equals(currentUser.getId(), targetUserId);
    }

    private void validateAccess(Long targetUserId) {
        User currentUser = authService.getCurrentUser();
        if (!hasAccess(currentUser, targetUserId)) {
            throw new AccessDeniedException("Access denied");
        }
    }

    public UserResponse inviteUser(UserRequest userRequest) {
        if (!authService.isOwner()) {
            throw new AccessDeniedException("Only OWNER can invite users");
        }

        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new RuntimeException("User with this email already exists");
        }

        User user = User.builder()
                .firstName(userRequest.getFirstName())
                .lastName(userRequest.getLastName())
                .email(userRequest.getEmail())
                .password(passwordEncoder.encode("defaultPassword123"))
                .role(User.Role.USER)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User invited successfully: {}", savedUser.getEmail());

        return UserResponse.from(savedUser);
    }

    public List<UserResponse> getAllUsers() {
        if (!authService.isOwner()) {
            throw new AccessDeniedException("Only OWNER can view all users");
        }

        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        validateAccess(id);

        return UserResponse.from(user);
    }

    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        validateAccess(id);

        existingUser.setFirstName(userRequest.getFirstName());
        existingUser.setLastName(userRequest.getLastName());
        existingUser.setEmail(userRequest.getEmail());

        if (userRequest.getPassword() != null && !userRequest.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        User currentUser = authService.getCurrentUser();
        if (currentUser.getRole() == User.Role.OWNER && userRequest.getRole() != null) {
            existingUser.setRole(userRequest.getRole());
        }

        User updatedUser = userRepository.save(existingUser);
        log.info("User updated successfully: {}", updatedUser.getEmail());

        return UserResponse.from(updatedUser);
    }

    public void deleteUser(Long id) {
        if (!authService.isOwner()) {
            throw new AccessDeniedException("Only OWNER can delete users");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        userRepository.delete(user);
        log.info("User deleted successfully: {}", user.getEmail());
    }

    public List<UserResponse> getGuests() {
        if (!authService.isOwner()) {
            throw new AccessDeniedException("Only OWNER can view guests");
        }

        return userRepository.findAllUser().stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
    }

    public UserResponse getCurrentUserProfile() {
        User currentUser = authService.getCurrentUser();
        return UserResponse.from(currentUser);
    }
}