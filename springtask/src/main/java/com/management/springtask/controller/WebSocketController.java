package com.management.springtask.controller;

import com.management.springtask.dto.MoveTaskRequest;
import com.management.springtask.model.BoardColumn;
import com.management.springtask.model.Task;
import com.management.springtask.repository.ColumnRepository;
import com.management.springtask.repository.TaskRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller // Note: NOT @RestController
public class WebSocketController {

    private final TaskRepository taskRepository;
    private final ColumnRepository columnRepository;

    public WebSocketController(TaskRepository taskRepository, ColumnRepository columnRepository) {
        this.taskRepository = taskRepository;
        this.columnRepository = columnRepository;
    }

    // 1. React sends a message to: /app/board/move
    @MessageMapping("/board/move")
    // 2. After this runs, the return value is sent to EVERYONE on: /topic/board/updates
    @SendTo("/topic/board/updates")
    public Task handleMoveTask(MoveTaskRequest request) {
        // Logic to update the DB
        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        BoardColumn targetColumn = columnRepository.findById(request.getTargetColumnId())
                .orElseThrow(() -> new RuntimeException("Column not found"));

        task.setColumn(targetColumn);
        task.setPosition(request.getNewPosition());

        Task savedTask = taskRepository.save(task);

        // This print will show up in your console when we connect React later
        System.out.println("⚡ WEBSOCKET MOVE: " + task.getTitle() + " moved to " + targetColumn.getTitle());

        return savedTask;
    }

}
