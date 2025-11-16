package com.kanban.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BoardResponse {
    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    private String ownerName;
    private List<ColumnResponse> columns;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @Data
    public static class ColumnResponse {
        private Long id;
        private String name;
        private Integer orderIndex;
        private List<TaskResponse> tasks;
    }
}

