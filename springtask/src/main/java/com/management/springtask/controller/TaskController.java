package com.management.springtask.controller;


import com.management.springtask.dto.MoveTaskRequest;
import com.management.springtask.model.BoardColumn;
import com.management.springtask.model.Task;
import com.management.springtask.repository.ColumnRepository;
import com.management.springtask.repository.TaskRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;
    private final ColumnRepository columnRepository;

    public TaskController(TaskRepository taskRepository, ColumnRepository columnRepository) {
        this.taskRepository = taskRepository;
        this.columnRepository = columnRepository;
    }

    @PostMapping("/move")
    public ResponseEntity<?> moveTask(@RequestBody MoveTaskRequest request) {
        // 1. Find the Task
        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // 2. Find the Target Column
        BoardColumn targetColumn = columnRepository.findById(request.getTargetColumnId())
                .orElseThrow(() -> new RuntimeException("Column not found"));

        // 3. Update the Task
        task.setColumn(targetColumn);
        task.setPosition(request.getNewPosition());

        // 4. Save (Hibernate handles the SQL UPDATE)
        taskRepository.save(task);

        return ResponseEntity.ok("Task moved successfully");
    }

    // Simple endpoint to create a new task
    @PostMapping
    public Task createTask(@RequestBody Task task) {
        return taskRepository.save(task);
    }
}

