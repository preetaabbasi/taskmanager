package com.awesome.taskmanager.config;

import com.awesome.taskmanager.model.Task;
import com.awesome.taskmanager.model.TaskStatus;
import com.awesome.taskmanager.repository.TaskRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

/**
 * Loads sample data into the H2 database on application startup.
 */
@Configuration
@Slf4j
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(TaskRepository repository) {
        return args -> {
            log.info("Initializing sample task data...");

            repository.save(Task.builder()
                    .title("Set up project structure")
                    .description("Initialize Spring Boot backend and React frontend")
                    .status(TaskStatus.DONE)
                    .dueDate(LocalDate.of(2026, 4, 10))
                    .build());

            repository.save(Task.builder()
                    .title("Implement REST API")
                    .description("Create CRUD endpoints for task management")
                    .status(TaskStatus.IN_PROGRESS)
                    .dueDate(LocalDate.of(2026, 4, 15))
                    .build());

            repository.save(Task.builder()
                    .title("Build React frontend")
                    .description("Create task list, form, and sorting components")
                    .status(TaskStatus.TODO)
                    .dueDate(LocalDate.of(2026, 4, 20))
                    .build());

            repository.save(Task.builder()
                    .title("Write unit tests")
                    .description("Add JUnit 5 tests for controller, service, and repository layers")
                    .status(TaskStatus.TODO)
                    .dueDate(LocalDate.of(2026, 4, 22))
                    .build());

            repository.save(Task.builder()
                    .title("Create documentation")
                    .description("Write README, architecture docs, and Postman collection")
                    .status(TaskStatus.TODO)
                    .build());

            log.info("Sample data initialized: {} tasks created", repository.count());
        };
    }
}

