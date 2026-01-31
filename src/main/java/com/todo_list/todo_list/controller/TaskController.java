package com.todo_list.todo_list.controller;

import com.todo_list.todo_list.dto.ApiResponse;
import com.todo_list.todo_list.dto.TaskRequest;
import com.todo_list.todo_list.dto.TaskResponse;
import com.todo_list.todo_list.model.Task;
import com.todo_list.todo_list.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "APIs for managing tasks")
public class TaskController {
    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "Create a new task", description = "Create a new task with the provided details")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Task created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(@Valid @RequestBody TaskRequest taskRequest) {
        TaskResponse taskResponse = taskService.createTask(taskRequest);
        return ResponseEntity.ok(ApiResponse.success(taskResponse, "Task created successfully"));
    }

    @Operation(summary = "Get all tasks", description = "Retrieve paginated list of tasks for the current user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tasks retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<TaskResponse> tasks = taskService.getAllTasks(pageable);
        return ResponseEntity.ok(ApiResponse.success(tasks, "Tasks retrieved successfully"));
    }

    @Operation(summary = "Get task by ID", description = "Retrieve a specific task by its ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Task retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Task not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getTaskById(@PathVariable Long id) {
        TaskResponse task = taskService.getTaskById(id);
        return ResponseEntity.ok(ApiResponse.success(task, "Task retrieved successfully"));
    }

    @Operation(summary = "Update task", description = "Update an existing task with new data")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Task updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Task not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest taskRequest) {
        TaskResponse task = taskService.updateTask(id, taskRequest);
        return ResponseEntity.ok(ApiResponse.success(task, "Task updated successfully"));
    }

    @Operation(summary = "Delete task", description = "Delete a task by its ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Task deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Task not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Task deleted successfully"));
    }

    @Operation(summary = "Mark task as completed", description = "Mark a task as completed")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Task marked as completed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Task not found")
    })
    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<TaskResponse>> markTaskAsCompleted(@PathVariable Long id) {
        TaskResponse task = taskService.markTaskAsCompleted(id);
        return ResponseEntity.ok(ApiResponse.success(task, "Task marked as completed"));
    }

    @Operation(summary = "Mark task as incomplete", description = "Mark a task as incomplete")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Task marked as incomplete"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Task not found")
    })
    @PatchMapping("/{id}/incomplete")
    public ResponseEntity<ApiResponse<TaskResponse>> markTaskAsIncomplete(@PathVariable Long id) {
        TaskResponse task = taskService.markTaskAsIncomplete(id);
        return ResponseEntity.ok(ApiResponse.success(task, "Task marked as incomplete"));
    }

    // البحث والتصفية
    @Operation(summary = "Search tasks", description = "Search tasks by keyword")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Search results retrieved successfully")
    })
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> searchTasks(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<TaskResponse> tasks = taskService.searchTasks(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(tasks, "Search results retrieved successfully"));
    }

    @Operation(summary = "Get tasks by status", description = "Get tasks filtered by status")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tasks filtered by status")
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getTasksByStatus(
            @PathVariable Task.Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<TaskResponse> tasks = taskService.getTasksByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(tasks, "Tasks filtered by status"));
    }

    @Operation(summary = "Get tasks by priority", description = "Get tasks filtered by priority")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tasks filtered by priority")
    })
    @GetMapping("/priority/{priority}")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getTasksByPriority(
            @PathVariable Task.Priority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<TaskResponse> tasks = taskService.getTasksByPriority(priority, pageable);
        return ResponseEntity.ok(ApiResponse.success(tasks, "Tasks filtered by priority"));
    }

    @Operation(summary = "Get tasks by category", description = "Get tasks filtered by category")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tasks filtered by category")
    })
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getTasksByCategory(
            @PathVariable Task.Category category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<TaskResponse> tasks = taskService.getTasksByCategory(category, pageable);
        return ResponseEntity.ok(ApiResponse.success(tasks, "Tasks filtered by category"));
    }

    @Operation(summary = "Get completed tasks", description = "Get all completed tasks")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Completed tasks retrieved")
    })
    @GetMapping("/completed")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getCompletedTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<TaskResponse> tasks = taskService.getCompletedTasks(pageable);
        return ResponseEntity.ok(ApiResponse.success(tasks, "Completed tasks retrieved"));
    }

    @Operation(summary = "Get pending tasks", description = "Get all pending tasks")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pending tasks retrieved")
    })
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getPendingTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<TaskResponse> tasks = taskService.getPendingTasks(pageable);
        return ResponseEntity.ok(ApiResponse.success(tasks, "Pending tasks retrieved"));
    }

    @Operation(summary = "Get overdue tasks", description = "Get all overdue tasks")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Overdue tasks retrieved")
    })
    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getOverdueTasks() {
        List<TaskResponse> tasks = taskService.getOverdueTasks();
        return ResponseEntity.ok(ApiResponse.success(tasks, "Overdue tasks retrieved"));
    }
}