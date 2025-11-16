package com.kanban.websocket;

import com.kanban.dto.response.TaskResponse;
import com.kanban.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class WebSocketController {
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private TaskService taskService;
    
    @MessageMapping("/board/{boardId}/task/update")
    @SendTo("/topic/board/{boardId}")
    public TaskResponse handleTaskUpdate(@org.springframework.messaging.handler.annotation.DestinationVariable Long boardId,
                                         Map<String, Object> update) {
        // Broadcast task update to all subscribers of this board
        return (TaskResponse) update.get("task");
    }
    
    public void broadcastTaskUpdate(Long boardId, TaskResponse task) {
        messagingTemplate.convertAndSend("/topic/board/" + boardId, task);
    }
    
    public void broadcastBoardUpdate(Long boardId, Object update) {
        messagingTemplate.convertAndSend("/topic/board/" + boardId, update);
    }
}

