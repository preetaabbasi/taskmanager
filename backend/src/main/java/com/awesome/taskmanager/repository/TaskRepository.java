package com.awesome.taskmanager.repository;

import com.awesome.taskmanager.model.Task;
import com.awesome.taskmanager.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for Task entities.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Find all tasks with a given status.
     */
    List<Task> findByStatus(TaskStatus status);

    /**
     * Find all tasks ordered by due date ascending (nulls last).
     */
    List<Task> findAllByOrderByDueDateAsc();

    /**
     * Find all tasks ordered by status ascending.
     */
    List<Task> findAllByOrderByStatusAsc();

    /**
     * Search tasks by title containing the given keyword (case-insensitive).
     */
    List<Task> findByTitleContainingIgnoreCase(String keyword);
}

