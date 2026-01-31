package com.todo_list.todo_list.integration;

import com.todo_list.todo_list.dto.TaskRequest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TaskIntegrationTest {
    private final TestRestTemplate restTemplate;

    public TaskIntegrationTest(TestRestTemplate restTemplate) {
    this.restTemplate = restTemplate;
    }

    @Test
    void createTask_ShouldReturnUnauthorized_WhenNoToken() {
        TaskRequest taskRequest = new TaskRequest();
        taskRequest.setTitle("Test Task");
        taskRequest.setDueDate(LocalDateTime.now().plusDays(1));

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/tasks", taskRequest, String.class);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void publicEndpoint_ShouldBeAccessible_WithoutAuth() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/test/public", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}