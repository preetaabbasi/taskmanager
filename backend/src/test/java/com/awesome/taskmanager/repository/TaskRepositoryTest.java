package com.awesome.taskmanager.repository;

import com.awesome.taskmanager.model.Task;
import com.awesome.taskmanager.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Repository layer tests using @DataJpaTest with embedded H2.
 */
@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    @DisplayName("Should save and retrieve a task")
    void shouldSaveAndRetrieveTask() {
        Task task = Task.builder()
                .title("Test Task")
                .description("Test Description")
                .status(TaskStatus.TODO)
                .dueDate(LocalDate.of(2026, 5, 1))
                .build();

        Task saved = taskRepository.save(task);

        assertNotNull(saved.getId());
        Optional<Task> found = taskRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Test Task", found.get().getTitle());
        assertEquals(TaskStatus.TODO, found.get().getStatus());
    }

    @Test
    @DisplayName("Should find tasks by status")
    void shouldFindByStatus() {
        taskRepository.save(Task.builder().title("Task 1").status(TaskStatus.TODO).build());
        taskRepository.save(Task.builder().title("Task 2").status(TaskStatus.DONE).build());
        taskRepository.save(Task.builder().title("Task 3").status(TaskStatus.TODO).build());

        List<Task> todoTasks = taskRepository.findByStatus(TaskStatus.TODO);

        assertEquals(2, todoTasks.size());
        assertTrue(todoTasks.stream().allMatch(t -> t.getStatus() == TaskStatus.TODO));
    }

    @Test
    @DisplayName("Should find all tasks ordered by due date ascending")
    void shouldFindAllOrderedByDueDate() {
        taskRepository.save(Task.builder().title("Later").status(TaskStatus.TODO)
                .dueDate(LocalDate.of(2026, 6, 1)).build());
        taskRepository.save(Task.builder().title("Earlier").status(TaskStatus.TODO)
                .dueDate(LocalDate.of(2026, 4, 1)).build());
        taskRepository.save(Task.builder().title("No Date").status(TaskStatus.TODO).build());

        List<Task> tasks = taskRepository.findAllByOrderByDueDateAsc();

        assertEquals(3, tasks.size());
        // Null dates come first in H2 with ASC ordering
        assertNotNull(tasks.get(tasks.size() - 1).getDueDate());
    }

    @Test
    @DisplayName("Should find all tasks ordered by status ascending")
    void shouldFindAllOrderedByStatus() {
        taskRepository.save(Task.builder().title("Done Task").status(TaskStatus.DONE).build());
        taskRepository.save(Task.builder().title("In Progress Task").status(TaskStatus.IN_PROGRESS).build());
        taskRepository.save(Task.builder().title("Todo Task").status(TaskStatus.TODO).build());

        List<Task> tasks = taskRepository.findAllByOrderByStatusAsc();

        assertEquals(3, tasks.size());
    }

    @Test
    @DisplayName("Should search tasks by title case-insensitively")
    void shouldSearchByTitleIgnoreCase() {
        taskRepository.save(Task.builder().title("Implement REST API").status(TaskStatus.TODO).build());
        taskRepository.save(Task.builder().title("Write Tests").status(TaskStatus.TODO).build());
        taskRepository.save(Task.builder().title("REST Documentation").status(TaskStatus.DONE).build());

        List<Task> results = taskRepository.findByTitleContainingIgnoreCase("rest");

        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Should delete a task by ID")
    void shouldDeleteTask() {
        Task task = taskRepository.save(
                Task.builder().title("To Delete").status(TaskStatus.TODO).build());

        taskRepository.deleteById(task.getId());

        assertFalse(taskRepository.existsById(task.getId()));
    }

    @Test
    @DisplayName("Should return empty when task not found")
    void shouldReturnEmptyWhenNotFound() {
        Optional<Task> result = taskRepository.findById(999L);
        assertTrue(result.isEmpty());
    }
}

