package com.awesome.taskmanager.exception;

/**
 * Exception thrown when a Task is not found by its ID.
 */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Task not found with id: " + id);
    }
}

