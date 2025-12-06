package com.management.springtask.dto;

import lombok.Data;

@Data
public class MoveTaskRequest {
    private Long taskId;
    private Long targetColumnId;
    private Double newPosition; // The magic number for sorting
}
