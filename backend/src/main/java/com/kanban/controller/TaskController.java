package com.kanban.controller;

import com.kanban.dto.request.TaskCreateRequest;
import com.kanban.dto.request.TaskUpdateRequest;
import com.kanban.dto.response.TaskResponse;
import com.kanban.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {
    @Autowired
    private TaskService taskService;
    
    @GetMapping("/column/{columnId}")
    public ResponseEntity<List<TaskResponse>> getTasksByColumn(@PathVariable Long columnId) {
        return ResponseEntity.ok(taskService.getTasksByColumn(columnId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }
    
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@RequestBody TaskCreateRequest request) {
        return ResponseEntity.ok(taskService.createTask(request));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id,
                                                   @RequestBody TaskUpdateRequest request) {
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }
    
    @PutMapping("/{id}/move")
    public ResponseEntity<TaskResponse> moveTask(@PathVariable Long id,
                                                @RequestBody Map<String, Object> request) {
        Long targetColumnId = Long.valueOf(request.get("targetColumnId").toString());
        Integer newOrderIndex = Integer.valueOf(request.get("newOrderIndex").toString());
        return ResponseEntity.ok(taskService.moveTask(id, targetColumnId, newOrderIndex));
    }
    
    @PutMapping("/{id}/progress")
    public ResponseEntity<TaskResponse> updateProgress(@PathVariable Long id,
                                                     @RequestBody Map<String, Integer> request) {
        return ResponseEntity.ok(taskService.updateProgress(id, request.get("progress")));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok().build();
    }
}

