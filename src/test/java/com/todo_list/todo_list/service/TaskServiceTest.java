package com.todo_list.todo_list.service;

import com.todo_list.todo_list.dto.TaskRequest;
import com.todo_list.todo_list.exception.AccessDeniedException;
import com.todo_list.todo_list.exception.ResourceNotFoundException;
import com.todo_list.todo_list.model.Task;
import com.todo_list.todo_list.model.User;
import com.todo_list.todo_list.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private TaskService taskService;

    private User testUser;
    private User testOwner;
    private Task testTask;
    private TaskRequest taskRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("user@test.com")
                .firstName("Test")
                .lastName("User")
                .role(User.Role.USER)
                .build();

        testOwner = User.builder()
                .id(2L)
                .email("owner@test.com")
                .firstName("Test")
                .lastName("Owner")
                .role(User.Role.OWNER)
                .build();

        testTask = Task.builder()
                .id(1L)
                .title("Test Task")
                .description("Test Description")
                .priority(Task.Priority.MEDIUM)
                .category(Task.Category.WORK)
                .status(Task.Status.PENDING)
                .completed(false)
                .dueDate(LocalDateTime.now().plusDays(1))
                .user(testUser)
                .build();

        taskRequest = new TaskRequest();
        taskRequest.setTitle("New Task");
        taskRequest.setDescription("New Description");
        taskRequest.setPriority(Task.Priority.HIGH);
        taskRequest.setCategory(Task.Category.PERSONAL);
        taskRequest.setDueDate(LocalDateTime.now().plusDays(2));
    }

    @org.testng.annotations.Test
    void createTask_ShouldCreateTaskSuccessfully() {
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        var result = taskService.createTask(taskRequest);

        assertNotNull(result);
        assertEquals(testTask.getTitle(), result.getTitle());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void getTaskById_ShouldReturnTask_WhenUserOwnsTask() {
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        var result = taskService.getTaskById(1L);

        assertNotNull(result);
        assertEquals(testTask.getId(), result.getId());
        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    void getTaskById_ShouldThrowException_WhenTaskNotFound() {
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            taskService.getTaskById(1L);
        });
    }

    @Test
    void getTaskById_ShouldAllowAccess_WhenUserIsOwner() {
        Task otherUserTask = Task.builder()
                .id(2L)
                .title("Other Task")
                .user(testOwner)
                .build();

        when(authService.getCurrentUser()).thenReturn(testOwner);
        when(taskRepository.findById(2L)).thenReturn(Optional.of(otherUserTask));

        var result = taskService.getTaskById(2L);

        assertNotNull(result);
        assertEquals(otherUserTask.getId(), result.getId());
    }

    @Test
    void updateTask_ShouldThrowException_WhenUserNotAuthorized() {
        Task otherUserTask = Task.builder()
                .id(2L)
                .title("Other Task")
                .user(testOwner)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(taskRepository.findById(2L)).thenReturn(Optional.of(otherUserTask));

        assertThrows(AccessDeniedException.class, () -> {
            taskService.updateTask(2L, taskRequest);
        });
    }

    @Test
    void getAllTasks_ShouldReturnUserTasks() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> taskPage = new PageImpl<>(List.of(testTask));

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(taskRepository.findByUserId(testUser.getId(), pageable)).thenReturn(taskPage);

        var result = taskService.getAllTasks(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(taskRepository, times(1)).findByUserId(testUser.getId(), pageable);
    }
}