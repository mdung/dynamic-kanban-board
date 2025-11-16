package com.kanban.controller;

import com.kanban.model.Column;
import com.kanban.service.ColumnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/columns")
@CrossOrigin(origins = "*")
public class ColumnController {
    @Autowired
    private ColumnService columnService;
    
    @GetMapping("/board/{boardId}")
    public ResponseEntity<List<Column>> getColumnsByBoard(@PathVariable Long boardId) {
        return ResponseEntity.ok(columnService.getColumnsByBoard(boardId));
    }
    
    @PostMapping
    public ResponseEntity<Column> createColumn(@RequestBody Map<String, Object> request) {
        Long boardId = Long.valueOf(request.get("boardId").toString());
        String name = request.get("name").toString();
        Integer orderIndex = request.get("orderIndex") != null ? 
            Integer.valueOf(request.get("orderIndex").toString()) : null;
        return ResponseEntity.ok(columnService.createColumn(boardId, name, orderIndex));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Column> updateColumn(@PathVariable Long id,
                                              @RequestBody Map<String, Object> request) {
        String name = request.get("name") != null ? request.get("name").toString() : null;
        Integer orderIndex = request.get("orderIndex") != null ? 
            Integer.valueOf(request.get("orderIndex").toString()) : null;
        return ResponseEntity.ok(columnService.updateColumn(id, name, orderIndex));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteColumn(@PathVariable Long id) {
        columnService.deleteColumn(id);
        return ResponseEntity.ok().build();
    }
}

