package com.awesome.taskmanager.service;

import com.awesome.taskmanager.exception.TaskNotFoundException;
import com.awesome.taskmanager.model.Task;
import com.awesome.taskmanager.model.TaskRequest;
import com.awesome.taskmanager.model.TaskResponse;
import com.awesome.taskmanager.model.TaskStatus;
import com.awesome.taskmanager.model.*;
import com.awesome.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TaskServiceImpl using Mockito.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task sampleTask;
    private TaskRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleTask = Task.builder()
                .id(1L)
                .title("Sample Task")
                .description("Sample Description")
                .status(TaskStatus.TODO)
                .dueDate(LocalDate.of(2026, 5, 1))
                .build();

        sampleRequest = TaskRequest.builder()
                .title("Sample Task")
                .description("Sample Description")
                .status(TaskStatus.TODO)
                .dueDate(LocalDate.of(2026, 5, 1))
                .build();
    }

    @Nested
    @DisplayName("getAllTasks")
    class GetAllTasksTests {

        @Test
        @DisplayName("Should return all tasks without sorting or search")
        void shouldReturnAllTasks() {
            when(taskRepository.findAll()).thenReturn(List.of(sampleTask));

            List<TaskResponse> result = taskService.getAllTasks(null, null);

            assertEquals(1, result.size());
            assertEquals("Sample Task", result.get(0).getTitle());
            verify(taskRepository).findAll();
        }

        @Test
        @DisplayName("Should return tasks sorted by due date")
        void shouldReturnTasksSortedByDueDate() {
            when(taskRepository.findAllByOrderByDueDateAsc()).thenReturn(List.of(sampleTask));

            List<TaskResponse> result = taskService.getAllTasks("dueDate", null);

            assertEquals(1, result.size());
            verify(taskRepository).findAllByOrderByDueDateAsc();
        }

        @Test
        @DisplayName("Should return tasks sorted by status")
        void shouldReturnTasksSortedByStatus() {
            when(taskRepository.findAllByOrderByStatusAsc()).thenReturn(List.of(sampleTask));

            List<TaskResponse> result = taskService.getAllTasks("status", null);

            assertEquals(1, result.size());
            verify(taskRepository).findAllByOrderByStatusAsc();
        }

        @Test
        @DisplayName("Should search tasks by title keyword")
        void shouldSearchTasksByTitle() {
            when(taskRepository.findByTitleContainingIgnoreCase("Sample"))
                    .thenReturn(List.of(sampleTask));

            List<TaskResponse> result = taskService.getAllTasks(null, "Sample");

            assertEquals(1, result.size());
            verify(taskRepository).findByTitleContainingIgnoreCase("Sample");
        }

        @Test
        @DisplayName("Should return empty list when no tasks exist")
        void shouldReturnEmptyList() {
            when(taskRepository.findAll()).thenReturn(List.of());

            List<TaskResponse> result = taskService.getAllTasks(null, null);

            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("getTaskById")
    class GetTaskByIdTests {

        @Test
        @DisplayName("Should return task when found")
        void shouldReturnTaskWhenFound() {
            when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

            TaskResponse result = taskService.getTaskById(1L);

            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals("Sample Task", result.getTitle());
        }

        @Test
        @DisplayName("Should throw TaskNotFoundException when task not found")
        void shouldThrowWhenNotFound() {
            when(taskRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(999L));
        }
    }

    @Nested
    @DisplayName("createTask")
    class CreateTaskTests {

        @Test
        @DisplayName("Should create and return a new task")
        void shouldCreateTask() {
            when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

            TaskResponse result = taskService.createTask(sampleRequest);

            assertNotNull(result);
            assertEquals("Sample Task", result.getTitle());
            assertEquals(TaskStatus.TODO, result.getStatus());
            verify(taskRepository).save(any(Task.class));
        }
    }

    @Nested
    @DisplayName("updateTask")
    class UpdateTaskTests {

        @Test
        @DisplayName("Should update an existing task")
        void shouldUpdateTask() {
            TaskRequest updateRequest = TaskRequest.builder()
                    .title("Updated Title")
                    .description("Updated Description")
                    .status(TaskStatus.IN_PROGRESS)
                    .dueDate(LocalDate.of(2026, 6, 1))
                    .build();

            Task updatedTask = Task.builder()
                    .id(1L)
                    .title("Updated Title")
                    .description("Updated Description")
                    .status(TaskStatus.IN_PROGRESS)
                    .dueDate(LocalDate.of(2026, 6, 1))
                    .build();

            when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
            when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);

            TaskResponse result = taskService.updateTask(1L, updateRequest);

            assertEquals("Updated Title", result.getTitle());
            assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        }

        @Test
        @DisplayName("Should throw TaskNotFoundException when updating non-existent task")
        void shouldThrowWhenUpdatingNonExistent() {
            when(taskRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(TaskNotFoundException.class,
                    () -> taskService.updateTask(999L, sampleRequest));
        }
    }

    @Nested
    @DisplayName("deleteTask")
    class DeleteTaskTests {

        @Test
        @DisplayName("Should delete an existing task")
        void shouldDeleteTask() {
            when(taskRepository.existsById(1L)).thenReturn(true);

            taskService.deleteTask(1L);

            verify(taskRepository).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw TaskNotFoundException when deleting non-existent task")
        void shouldThrowWhenDeletingNonExistent() {
            when(taskRepository.existsById(999L)).thenReturn(false);

            assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask(999L));
            verify(taskRepository, never()).deleteById(any());
        }
    }
}

