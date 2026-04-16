package com.awesome.taskmanager.service;

import com.awesome.taskmanager.exception.TaskNotFoundException;
import com.awesome.taskmanager.model.Task;
import com.awesome.taskmanager.model.TaskRequest;
import com.awesome.taskmanager.model.TaskResponse;
import com.awesome.taskmanager.repository.TaskRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link TaskService} providing CRUD operations for Tasks.
 * Uses constructor injection, SLF4J logging with entry/exit patterns.
 */
@Service
@Slf4j
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(String sortBy, String search) {
        log.debug("getAllTasks(sortBy={}, search={})", sortBy, search);

        List<Task> tasks;

        if (search != null && !search.isBlank()) {
            tasks = taskRepository.findByTitleContainingIgnoreCase(search.trim());
        } else if ("dueDate".equalsIgnoreCase(sortBy)) {
            tasks = taskRepository.findAllByOrderByDueDateAsc();
        } else if ("status".equalsIgnoreCase(sortBy)) {
            tasks = taskRepository.findAllByOrderByStatusAsc();
        } else {
            tasks = taskRepository.findAll();
        }

        List<TaskResponse> result = tasks.stream()
                .map(TaskResponse::fromEntity)
                .toList();

        log.debug("getAllTasks returning {} tasks", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        log.debug("getTaskById(id={})", id);
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        TaskResponse response = TaskResponse.fromEntity(task);
        log.debug("getTaskById returning task: {}", response.getTitle());
        return response;
    }

    @Override
    public TaskResponse createTask(TaskRequest request) {
        log.debug("createTask(title={})", request.getTitle());

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus())
                .dueDate(request.getDueDate())
                .build();

        Task saved = taskRepository.save(task);
        TaskResponse response = TaskResponse.fromEntity(saved);
        log.info("Created task with id={}", saved.getId());
        return response;
    }

    @Override
    public TaskResponse updateTask(Long id, TaskRequest request) {
        log.debug("updateTask(id={}, title={})", id, request.getTitle());

        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        existing.setStatus(request.getStatus());
        existing.setDueDate(request.getDueDate());

        Task updated = taskRepository.save(existing);
        TaskResponse response = TaskResponse.fromEntity(updated);
        log.info("Updated task with id={}", updated.getId());
        return response;
    }

    @Override
    public void deleteTask(Long id) {
        log.debug("deleteTask(id={})", id);

        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }

        taskRepository.deleteById(id);
        log.info("Deleted task with id={}", id);
    }
}

