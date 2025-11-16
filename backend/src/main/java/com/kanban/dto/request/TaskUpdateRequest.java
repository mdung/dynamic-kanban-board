package com.kanban.dto.request;

import com.kanban.model.Task;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class TaskUpdateRequest {
    private String title;
    private String description;
    private Long assigneeId;
    private Task.Priority priority;
    private LocalDate dueDate;
    private Integer progress;
    private List<String> tags;
}

