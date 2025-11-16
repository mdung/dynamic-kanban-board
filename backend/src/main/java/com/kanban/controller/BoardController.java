package com.kanban.controller;

import com.kanban.dto.response.BoardResponse;
import com.kanban.security.UserPrincipal;
import com.kanban.service.BoardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/boards")
@CrossOrigin(origins = "*")
public class BoardController {
    @Autowired
    private BoardService boardService;
    
    @GetMapping
    public ResponseEntity<List<BoardResponse>> getAllBoards(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.ok(boardService.getAllBoards(userPrincipal.getId()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BoardResponse> getBoardById(@PathVariable Long id) {
        return ResponseEntity.ok(boardService.getBoardById(id));
    }
    
    @PostMapping
    public ResponseEntity<BoardResponse> createBoard(@RequestBody Map<String, String> request,
                                                     @AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.ok(boardService.createBoard(
            request.get("name"),
            request.get("description"),
            userPrincipal.getId()
        ));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<BoardResponse> updateBoard(@PathVariable Long id,
                                                     @RequestBody Map<String, String> request) {
        return ResponseEntity.ok(boardService.updateBoard(
            id,
            request.get("name"),
            request.get("description")
        ));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBoard(@PathVariable Long id) {
        boardService.deleteBoard(id);
        return ResponseEntity.ok().build();
    }
}

