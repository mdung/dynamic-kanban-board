package com.kanban.dto.request;

import com.kanban.model.Task;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class TaskCreateRequest {
    @NotBlank
    private String title;
    
    private String description;
    
    private Long columnId;
    
    private Long assigneeId;
    
    private Task.Priority priority;
    
    private LocalDate dueDate;
    
    private List<String> tags;
}

