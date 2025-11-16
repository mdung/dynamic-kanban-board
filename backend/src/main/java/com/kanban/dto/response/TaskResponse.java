package com.kanban.dto.response;

import com.kanban.model.Task;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private Long columnId;
    private String columnName;
    private Long assigneeId;
    private String assigneeName;
    private Task.Priority priority;
    private LocalDate dueDate;
    private Integer progress;
    private List<String> tags;
    private Integer orderIndex;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

