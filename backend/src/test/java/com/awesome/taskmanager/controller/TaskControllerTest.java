package com.awesome.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.awesome.taskmanager.exception.TaskNotFoundException;
import com.awesome.taskmanager.model.TaskRequest;
import com.awesome.taskmanager.model.TaskResponse;
import com.awesome.taskmanager.model.TaskStatus;
import com.awesome.taskmanager.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller layer tests using @WebMvcTest and MockMvc.
 */
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    private ObjectMapper objectMapper;
    private TaskResponse sampleResponse;
    private TaskRequest sampleRequest;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        sampleResponse = TaskResponse.builder()
                .id(1L)
                .title("Test Task")
                .description("Test Description")
                .status(TaskStatus.TODO)
                .dueDate(LocalDate.of(2026, 5, 1))
                .build();

        sampleRequest = TaskRequest.builder()
                .title("Test Task")
                .description("Test Description")
                .status(TaskStatus.TODO)
                .dueDate(LocalDate.of(2026, 5, 1))
                .build();
    }

    @Nested
    @DisplayName("GET /api/tasks")
    class GetAllTasksTests {

        @Test
        @DisplayName("Should return all tasks")
        void shouldReturnAllTasks() throws Exception {
            when(taskService.getAllTasks(null, null))
                    .thenReturn(List.of(sampleResponse));

            mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].title").value("Test Task"))
                    .andExpect(jsonPath("$[0].status").value("TODO"));
        }

        @Test
        @DisplayName("Should return empty list when no tasks")
        void shouldReturnEmptyList() throws Exception {
            when(taskService.getAllTasks(null, null)).thenReturn(List.of());

            mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("Should sort tasks by status")
        void shouldSortByStatus() throws Exception {
            when(taskService.getAllTasks("status", null))
                    .thenReturn(List.of(sampleResponse));

            mockMvc.perform(get("/api/tasks").param("sortBy", "status"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));
        }

        @Test
        @DisplayName("Should search tasks by keyword")
        void shouldSearchByKeyword() throws Exception {
            when(taskService.getAllTasks(null, "Test"))
                    .thenReturn(List.of(sampleResponse));

            mockMvc.perform(get("/api/tasks").param("search", "Test"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));
        }
    }

    @Nested
    @DisplayName("GET /api/tasks/{id}")
    class GetTaskByIdTests {

        @Test
        @DisplayName("Should return task when found")
        void shouldReturnTask() throws Exception {
            when(taskService.getTaskById(1L)).thenReturn(sampleResponse);

            mockMvc.perform(get("/api/tasks/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.title").value("Test Task"))
                    .andExpect(jsonPath("$.status").value("TODO"))
                    .andExpect(jsonPath("$.dueDate").value("2026-05-01"));
        }

        @Test
        @DisplayName("Should return 404 when task not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(taskService.getTaskById(999L))
                    .thenThrow(new TaskNotFoundException(999L));

            mockMvc.perform(get("/api/tasks/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Task not found with id: 999"));
        }
    }

    @Nested
    @DisplayName("POST /api/tasks")
    class CreateTaskTests {

        @Test
        @DisplayName("Should create a task and return 201")
        void shouldCreateTask() throws Exception {
            when(taskService.createTask(any(TaskRequest.class))).thenReturn(sampleResponse);

            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.title").value("Test Task"));
        }

        @Test
        @DisplayName("Should return 400 when title is blank")
        void shouldReturn400WhenTitleBlank() throws Exception {
            TaskRequest invalidRequest = TaskRequest.builder()
                    .title("")
                    .status(TaskStatus.TODO)
                    .build();

            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.title").exists());
        }

        @Test
        @DisplayName("Should return 400 when title exceeds 100 chars")
        void shouldReturn400WhenTitleTooLong() throws Exception {
            TaskRequest invalidRequest = TaskRequest.builder()
                    .title("A".repeat(101))
                    .status(TaskStatus.TODO)
                    .build();

            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.title").exists());
        }

        @Test
        @DisplayName("Should return 400 when status is null")
        void shouldReturn400WhenStatusNull() throws Exception {
            TaskRequest invalidRequest = TaskRequest.builder()
                    .title("Valid Title")
                    .status(null)
                    .build();

            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.status").exists());
        }

        @Test
        @DisplayName("Should return 400 when description exceeds 500 chars")
        void shouldReturn400WhenDescriptionTooLong() throws Exception {
            TaskRequest invalidRequest = TaskRequest.builder()
                    .title("Valid Title")
                    .description("A".repeat(501))
                    .status(TaskStatus.TODO)
                    .build();

            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.description").exists());
        }
    }

    @Nested
    @DisplayName("PUT /api/tasks/{id}")
    class UpdateTaskTests {

        @Test
        @DisplayName("Should update a task and return 200")
        void shouldUpdateTask() throws Exception {
            TaskResponse updatedResponse = TaskResponse.builder()
                    .id(1L)
                    .title("Updated Task")
                    .description("Updated Description")
                    .status(TaskStatus.IN_PROGRESS)
                    .build();

            when(taskService.updateTask(eq(1L), any(TaskRequest.class)))
                    .thenReturn(updatedResponse);

            TaskRequest updateRequest = TaskRequest.builder()
                    .title("Updated Task")
                    .description("Updated Description")
                    .status(TaskStatus.IN_PROGRESS)
                    .build();

            mockMvc.perform(put("/api/tasks/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Updated Task"))
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        }

        @Test
        @DisplayName("Should return 404 when updating non-existent task")
        void shouldReturn404WhenUpdatingNonExistent() throws Exception {
            when(taskService.updateTask(eq(999L), any(TaskRequest.class)))
                    .thenThrow(new TaskNotFoundException(999L));

            mockMvc.perform(put("/api/tasks/999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should return 400 for invalid update payload")
        void shouldReturn400ForInvalidUpdate() throws Exception {
            TaskRequest invalidRequest = TaskRequest.builder()
                    .title("")
                    .status(TaskStatus.TODO)
                    .build();

            mockMvc.perform(put("/api/tasks/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("DELETE /api/tasks/{id}")
    class DeleteTaskTests {

        @Test
        @DisplayName("Should delete a task and return 204")
        void shouldDeleteTask() throws Exception {
            doNothing().when(taskService).deleteTask(1L);

            mockMvc.perform(delete("/api/tasks/1"))
                    .andExpect(status().isNoContent());

            verify(taskService).deleteTask(1L);
        }

        @Test
        @DisplayName("Should return 404 when deleting non-existent task")
        void shouldReturn404WhenDeletingNonExistent() throws Exception {
            doThrow(new TaskNotFoundException(999L)).when(taskService).deleteTask(999L);

            mockMvc.perform(delete("/api/tasks/999"))
                    .andExpect(status().isNotFound());
        }
    }
}

