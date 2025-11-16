package com.kanban.service;

import com.kanban.model.Column;
import com.kanban.model.Task;
import com.kanban.repository.ColumnRepository;
import com.kanban.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AutoAdjustmentService {
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private ColumnRepository columnRepository;
    
    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    @Transactional
    public void autoAdjustTasks() {
        // Adjust tasks based on progress
        List<Task> allTasks = taskRepository.findAll();
        for (Task task : allTasks) {
            adjustTaskColumn(task);
        }
        
        // Handle overdue tasks
        handleOverdueTasks();
        
        // Handle urgent tasks (due within 24 hours)
        handleUrgentTasks();
    }
    
    @Transactional
    public void adjustTaskColumn(Task task) {
        Integer progress = task.getProgress();
        Column currentColumn = task.getColumn();
        Column targetColumn = null;
        
        // Determine target column based on progress
        if (progress == null) progress = 0;
        
        if (progress == 0) {
            targetColumn = findColumnByName(currentColumn.getBoard(), "Backlog", "To Do");
        } else if (progress > 0 && progress <= 25) {
            targetColumn = findColumnByName(currentColumn.getBoard(), "To Do");
        } else if (progress > 25 && progress <= 50) {
            targetColumn = findColumnByName(currentColumn.getBoard(), "In Progress");
        } else if (progress > 50 && progress <= 75) {
            targetColumn = findColumnByName(currentColumn.getBoard(), "Review");
        } else if (progress > 75 && progress < 100) {
            targetColumn = findColumnByName(currentColumn.getBoard(), "Review");
        } else if (progress == 100) {
            targetColumn = findColumnByName(currentColumn.getBoard(), "Done");
        }
        
        // Move task if column changed
        if (targetColumn != null && !targetColumn.getId().equals(currentColumn.getId())) {
            task.setColumn(targetColumn);
            // Set order to end of column
            List<Task> tasks = taskRepository.findByColumnIdOrderByOrderIndexAsc(targetColumn.getId());
            task.setOrderIndex(tasks.size());
            taskRepository.save(task);
        }
    }
    
    @Transactional
    public void handleOverdueTasks() {
        LocalDate today = LocalDate.now();
        List<Task> overdueTasks = taskRepository.findByDueDateBeforeAndProgressLessThan(today, 100);
        
        for (Task task : overdueTasks) {
            // Move to top of current column or create urgent column
            task.setPriority(Task.Priority.URGENT);
            List<Task> tasks = taskRepository.findByColumnIdOrderByOrderIndexAsc(task.getColumn().getId());
            task.setOrderIndex(0); // Move to top
            taskRepository.save(task);
        }
    }
    
    @Transactional
    public void handleUrgentTasks() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Task> urgentTasks = taskRepository.findAll().stream()
            .filter(task -> task.getDueDate() != null 
                && task.getDueDate().isBefore(tomorrow) 
                && task.getDueDate().isAfter(LocalDate.now().minusDays(1))
                && task.getProgress() < 100)
            .toList();
        
        for (Task task : urgentTasks) {
            if (task.getPriority() != Task.Priority.URGENT) {
                task.setPriority(Task.Priority.HIGH);
                taskRepository.save(task);
            }
        }
    }
    
    private Column findColumnByName(com.kanban.model.Board board, String... names) {
        for (String name : names) {
            for (Column column : board.getColumns()) {
                if (column.getName().equalsIgnoreCase(name)) {
                    return column;
                }
            }
        }
        return null;
    }
}

