package com.awesome.taskmanager.service;

import com.awesome.taskmanager.model.TaskRequest;
import com.awesome.taskmanager.model.TaskResponse;

import java.util.List;

/**
 * Service interface for Task CRUD operations.
 */
public interface TaskService {

    /**
     * Retrieve all tasks.
     *
     * @param sortBy optional sort field: "status" or "dueDate"
     * @param search optional search keyword for title
     * @return list of task responses
     */
    List<TaskResponse> getAllTasks(String sortBy, String search);

    /**
     * Retrieve a single task by its ID.
     *
     * @param id the task ID
     * @return the task response
     */
    TaskResponse getTaskById(Long id);

    /**
     * Create a new task.
     *
     * @param request the task creation request
     * @return the created task response
     */
    TaskResponse createTask(TaskRequest request);

    /**
     * Update an existing task.
     *
     * @param id      the task ID
     * @param request the task update request
     * @return the updated task response
     */
    TaskResponse updateTask(Long id, TaskRequest request);

    /**
     * Delete a task by its ID.
     *
     * @param id the task ID
     */
    void deleteTask(Long id);
}

