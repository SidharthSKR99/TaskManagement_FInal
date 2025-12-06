package com.management.springtask.repository;

import com.management.springtask.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// <Task, Long> means: This repo manages "Task" objects, and the ID is a "Long".
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // Magic Method: Spring automatically writes the SQL for this!
    // It finds tasks by column ID and sorts them by position.
    // List<Task> findByColumnIdOrderByPositionAsc(Long columnId);
}
