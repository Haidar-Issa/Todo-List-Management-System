package com.todo_list.todo_list.service;

import com.todo_list.todo_list.dto.TaskRequest;
import com.todo_list.todo_list.dto.TaskResponse;
import com.todo_list.todo_list.exception.AccessDeniedException;
import com.todo_list.todo_list.exception.ResourceNotFoundException;
import com.todo_list.todo_list.model.Task;
import com.todo_list.todo_list.model.User;
import com.todo_list.todo_list.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;
    private final AuthService authService;

    private boolean hasTaskAccess(User currentUser, Task task) {
        return currentUser.getRole() == User.Role.OWNER ||
                Objects.equals(task.getUser().getId(), currentUser.getId());
    }

    private void validateTaskAccess(User currentUser, Task task, String action) {
        if (!hasTaskAccess(currentUser, task)) {
            throw new AccessDeniedException("Access denied to " + action + " this task");
        }
    }

    public TaskResponse createTask(TaskRequest taskRequest) {
        User currentUser = authService.getCurrentUser();

        Task task = Task.builder()
                .title(taskRequest.getTitle())
                .description(taskRequest.getDescription())
                .priority(taskRequest.getPriority())
                .category(taskRequest.getCategory())
                .status(Task.Status.PENDING)
                .completed(false)
                .dueDate(taskRequest.getDueDate())
                .user(currentUser)
                .build();

        Task savedTask = taskRepository.save(task);
        log.info("Task created successfully: {} by user: {}", task.getTitle(), currentUser.getEmail());

        return TaskResponse.from(savedTask);
    }

    public Page<TaskResponse> getAllTasks(Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        return taskRepository.findByUserId(currentUser.getId(), pageable)
                .map(TaskResponse::from);
    }

    public TaskResponse getTaskById(Long id) {
        User currentUser = authService.getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        validateTaskAccess(currentUser, task, "view");

        return TaskResponse.from(task);
    }

    public TaskResponse updateTask(Long id, TaskRequest taskRequest) {
        User currentUser = authService.getCurrentUser();
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        validateTaskAccess(currentUser, existingTask, "update");

        existingTask.setTitle(taskRequest.getTitle());
        existingTask.setDescription(taskRequest.getDescription());
        existingTask.setPriority(taskRequest.getPriority());
        existingTask.setCategory(taskRequest.getCategory());
        existingTask.setDueDate(taskRequest.getDueDate());

        Task updatedTask = taskRepository.save(existingTask);
        log.info("Task updated successfully: {} by user: {}", updatedTask.getTitle(), currentUser.getEmail());

        return TaskResponse.from(updatedTask);
    }

    public void deleteTask(Long id) {
        User currentUser = authService.getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        validateTaskAccess(currentUser, task, "delete");

        taskRepository.delete(task);
        log.info("Task deleted successfully: {} by user: {}", task.getTitle(), currentUser.getEmail());
    }

    public TaskResponse markTaskAsCompleted(Long id) {
        User currentUser = authService.getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        validateTaskAccess(currentUser, task, "update");

        task.setCompleted(true);
        task.setStatus(Task.Status.COMPLETED);

        Task updatedTask = taskRepository.save(task);
        log.info("Task marked as completed: {} by user: {}", task.getTitle(), currentUser.getEmail());

        return TaskResponse.from(updatedTask);
    }

    public TaskResponse markTaskAsIncomplete(Long id) {
        User currentUser = authService.getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        validateTaskAccess(currentUser, task, "update");

        task.setCompleted(false);
        task.setStatus(Task.Status.PENDING);

        Task updatedTask = taskRepository.save(task);
        log.info("Task marked as incomplete: {} by user: {}", task.getTitle(), currentUser.getEmail());

        return TaskResponse.from(updatedTask);
    }

    // باقي دوال البحث والتصفية بنفس المنطق...
    public Page<TaskResponse> searchTasks(String keyword, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        return taskRepository.searchByKeyword(currentUser.getId(), keyword, pageable)
                .map(TaskResponse::from);
    }

    public Page<TaskResponse> getTasksByStatus(Task.Status status, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        return taskRepository.findByUserIdAndStatus(currentUser.getId(), status, pageable)
                .map(TaskResponse::from);
    }

    public Page<TaskResponse> getTasksByPriority(Task.Priority priority, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        return taskRepository.findByUserIdAndPriority(currentUser.getId(), priority, pageable)
                .map(TaskResponse::from);
    }

    public Page<TaskResponse> getTasksByCategory(Task.Category category, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        return taskRepository.findByUserIdAndCategory(currentUser.getId(), category, pageable)
                .map(TaskResponse::from);
    }

    public Page<TaskResponse> getCompletedTasks(Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        return taskRepository.findByUserIdAndCompletedTrue(currentUser.getId(), pageable)
                .map(TaskResponse::from);
    }

    public Page<TaskResponse> getPendingTasks(Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        return taskRepository.findByUserIdAndCompletedFalse(currentUser.getId(), pageable)
                .map(TaskResponse::from);
    }

    public List<TaskResponse> getOverdueTasks() {
        User currentUser = authService.getCurrentUser();
        return taskRepository.findOverdueTasks(currentUser.getId(), LocalDateTime.now())
                .stream()
                .map(TaskResponse::from)
                .collect(Collectors.toList());
    }
}