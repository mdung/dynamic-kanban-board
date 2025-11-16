package com.kanban.service;

import com.kanban.model.Task;
import com.kanban.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {
    @Autowired
    private TaskRepository taskRepository;
    
    public Map<String, Object> getBoardAnalytics(Long boardId) {
        List<Task> tasks = taskRepository.findAllByBoardId(boardId);
        
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalTasks", tasks.size());
        analytics.put("completedTasks", tasks.stream().filter(t -> t.getProgress() == 100).count());
        analytics.put("inProgressTasks", tasks.stream().filter(t -> t.getProgress() > 0 && t.getProgress() < 100).count());
        analytics.put("overdueTasks", tasks.stream()
            .filter(t -> t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()) && t.getProgress() < 100)
            .count());
        
        return analytics;
    }
}

