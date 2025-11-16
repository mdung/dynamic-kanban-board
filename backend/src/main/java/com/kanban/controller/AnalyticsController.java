package com.kanban.controller;

import com.kanban.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {
    @Autowired
    private AnalyticsService analyticsService;
    
    @GetMapping("/board/{boardId}")
    public ResponseEntity<Map<String, Object>> getBoardAnalytics(@PathVariable Long boardId) {
        return ResponseEntity.ok(analyticsService.getBoardAnalytics(boardId));
    }
}

