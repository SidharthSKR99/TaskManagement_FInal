package com.management.springtask.controller;

import com.management.springtask.dto.MoveTaskRequest;
import com.management.springtask.model.BoardColumn;
import com.management.springtask.model.Task;
import com.management.springtask.repository.ColumnRepository;
import com.management.springtask.repository.TaskRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;
    private final ColumnRepository columnRepository;
    private final com.management.springtask.repository.UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public TaskController(TaskRepository taskRepository,
            ColumnRepository columnRepository,
            com.management.springtask.repository.UserRepository userRepository,
            SimpMessagingTemplate messagingTemplate) {
        this.taskRepository = taskRepository;
        this.columnRepository = columnRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    // 1. Create New Task
    @PostMapping
    public Task createTask(@RequestBody Task task) {
        if (task.getColumn() != null && task.getColumn().getId() != null) {
            BoardColumn col = columnRepository.findById(task.getColumn().getId())
                    .orElseThrow();
            task.setColumn(col);
        }

        if (task.getPosition() == null) {
            task.setPosition(System.currentTimeMillis() / 1000.0);
        }

        Task savedTask = taskRepository.save(task);
        messagingTemplate.convertAndSend("/topic/board/updates", "Task Created");
        return savedTask;
    }

    // 2. Assign Task
    @PutMapping("/{id}/assign")
    public Task assignTask(@PathVariable Long id, @RequestBody java.util.Map<String, Long> payload) {
        Task task = taskRepository.findById(id).orElseThrow();
        Long userId = payload.get("userId");

        if (userId != null) {
            com.management.springtask.model.User user = userRepository.findById(userId).orElseThrow();
            task.setAssignee(user);
        } else {
            task.setAssignee(null); // Unassign
        }

        Task saved = taskRepository.save(task);
        messagingTemplate.convertAndSend("/topic/board/updates", "Task Assigned");
        return saved;
    }

    // 3. Set Deadline
    @PutMapping("/{id}/deadline")
    public Task setDeadline(@PathVariable Long id, @RequestBody java.util.Map<String, String> payload) {
        Task task = taskRepository.findById(id).orElseThrow();
        String dateStr = payload.get("deadline");

        if (dateStr != null && !dateStr.isEmpty()) {
            task.setDeadline(java.time.LocalDateTime.parse(dateStr));
        } else {
            task.setDeadline(null);
        }

        Task saved = taskRepository.save(task);
        messagingTemplate.convertAndSend("/topic/board/updates", "Deadline Set");
        return saved;
    }

    // 4. Legacy Move Endpoint
    @PostMapping("/move")
    public ResponseEntity<?> moveTask(@RequestBody MoveTaskRequest request) {
        return ResponseEntity.ok("Use WebSocket for moves!");
    }
}