package com.kanban.service;

import com.kanban.dto.request.TaskCreateRequest;
import com.kanban.dto.request.TaskUpdateRequest;
import com.kanban.dto.response.TaskResponse;
import com.kanban.exception.ResourceNotFoundException;
import com.kanban.model.Column;
import com.kanban.model.Task;
import com.kanban.model.TaskHistory;
import com.kanban.model.User;
import com.kanban.repository.ColumnRepository;
import com.kanban.repository.TaskRepository;
import com.kanban.repository.TaskHistoryRepository;
import com.kanban.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private ColumnRepository columnRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TaskHistoryRepository taskHistoryRepository;
    
    @Autowired
    private AutoAdjustmentService autoAdjustmentService;
    
    @Autowired
    private com.kanban.websocket.WebSocketController webSocketController;
    
    public List<TaskResponse> getTasksByColumn(Long columnId) {
        return taskRepository.findByColumnIdOrderByOrderIndexAsc(columnId).stream()
            .map(TaskService::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        return convertToResponse(task);
    }
    
    @Transactional
    public TaskResponse createTask(TaskCreateRequest request) {
        Column column = columnRepository.findById(request.getColumnId())
            .orElseThrow(() -> new ResourceNotFoundException("Column not found"));
        
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setColumn(column);
        task.setPriority(request.getPriority() != null ? request.getPriority() : Task.Priority.MEDIUM);
        task.setDueDate(request.getDueDate());
        task.setTags(request.getTags());
        task.setProgress(0);
        
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            task.setAssignee(assignee);
        }
        
        // Set order index
        List<Task> tasks = taskRepository.findByColumnIdOrderByOrderIndexAsc(column.getId());
        task.setOrderIndex(tasks.size());
        
        task = taskRepository.save(task);
        
        // Record history
        recordHistory(task, "CREATED", null, null);
        
        TaskResponse response = convertToResponse(task);
        webSocketController.broadcastTaskUpdate(task.getColumn().getBoard().getId(), response);
        
        return response;
    }
    
    @Transactional
    public TaskResponse updateTask(Long id, TaskUpdateRequest request) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        
        String oldValue = task.toString();
        
        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            task.setAssignee(assignee);
        }
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());
        if (request.getProgress() != null) {
            task.setProgress(request.getProgress());
            // Auto-adjust column based on progress
            autoAdjustmentService.adjustTaskColumn(task);
        }
        if (request.getTags() != null) task.setTags(request.getTags());
        
        task = taskRepository.save(task);
        
        recordHistory(task, "UPDATED", oldValue, task.toString());
        
        TaskResponse response = convertToResponse(task);
        webSocketController.broadcastTaskUpdate(task.getColumn().getBoard().getId(), response);
        
        return response;
    }
    
    @Transactional
    public TaskResponse moveTask(Long taskId, Long targetColumnId, Integer newOrderIndex) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        
        Column oldColumn = task.getColumn();
        Column newColumn = columnRepository.findById(targetColumnId)
            .orElseThrow(() -> new ResourceNotFoundException("Column not found"));
        
        task.setColumn(newColumn);
        task.setOrderIndex(newOrderIndex);
        
        task = taskRepository.save(task);
        
        recordHistory(task, "MOVED", oldColumn.getName(), newColumn.getName());
        
        return convertToResponse(task);
    }
    
    @Transactional
    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        taskRepository.delete(task);
    }
    
    @Transactional
    public TaskResponse updateProgress(Long id, Integer progress) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        
        Integer oldProgress = task.getProgress();
        task.setProgress(progress);
        task = taskRepository.save(task);
        
        // Auto-adjust column based on progress
        autoAdjustmentService.adjustTaskColumn(task);
        
        recordHistory(task, "PROGRESS_UPDATED", String.valueOf(oldProgress), String.valueOf(progress));
        
        return convertToResponse(task);
    }
    
    private void recordHistory(Task task, String action, String oldValue, String newValue) {
        TaskHistory history = new TaskHistory();
        history.setTask(task);
        history.setAction(action);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        taskHistoryRepository.save(history);
    }
    
    public static TaskResponse convertToResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setColumnId(task.getColumn().getId());
        response.setColumnName(task.getColumn().getName());
        if (task.getAssignee() != null) {
            response.setAssigneeId(task.getAssignee().getId());
            response.setAssigneeName(task.getAssignee().getUsername());
        }
        response.setPriority(task.getPriority());
        response.setDueDate(task.getDueDate());
        response.setProgress(task.getProgress());
        response.setTags(task.getTags());
        response.setOrderIndex(task.getOrderIndex());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());
        return response;
    }
}

