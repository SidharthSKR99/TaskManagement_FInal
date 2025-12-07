package com.management.springtask.dto;

public class MoveTaskRequest {
    private Long taskId;
    private Long targetColumnId;
    private Double newPosition;

    public MoveTaskRequest() {
    }

    public MoveTaskRequest(Long taskId, Long targetColumnId, Double newPosition) {
        this.taskId = taskId;
        this.targetColumnId = targetColumnId;
        this.newPosition = newPosition;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getTargetColumnId() {
        return targetColumnId;
    }

    public void setTargetColumnId(Long targetColumnId) {
        this.targetColumnId = targetColumnId;
    }

    public Double getNewPosition() {
        return newPosition;
    }

    public void setNewPosition(Double newPosition) {
        this.newPosition = newPosition;
    }
}
