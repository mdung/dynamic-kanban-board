package com.kanban.service;

import com.kanban.dto.response.BoardResponse;
import com.kanban.exception.ResourceNotFoundException;
import com.kanban.model.Board;
import com.kanban.model.Column;
import com.kanban.model.User;
import com.kanban.repository.BoardRepository;
import com.kanban.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BoardService {
    @Autowired
    private BoardRepository boardRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public List<BoardResponse> getAllBoards(Long userId) {
        return boardRepository.findByOwnerId(userId).stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public BoardResponse getBoardById(Long id) {
        Board board = boardRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Board not found"));
        return convertToResponse(board);
    }
    
    @Transactional
    public BoardResponse createBoard(String name, String description, Long ownerId) {
        User owner = userRepository.findById(ownerId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Board board = new Board();
        board.setName(name);
        board.setDescription(description);
        board.setOwner(owner);
        
        board = boardRepository.save(board);
        
        // Create default columns
        createDefaultColumns(board);
        
        return convertToResponse(board);
    }
    
    @Transactional
    public BoardResponse updateBoard(Long id, String name, String description) {
        Board board = boardRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Board not found"));
        
        if (name != null) board.setName(name);
        if (description != null) board.setDescription(description);
        
        board = boardRepository.save(board);
        return convertToResponse(board);
    }
    
    @Transactional
    public void deleteBoard(Long id) {
        Board board = boardRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Board not found"));
        boardRepository.delete(board);
    }
    
    private void createDefaultColumns(Board board) {
        String[] defaultColumns = {"Backlog", "To Do", "In Progress", "Review", "Done"};
        for (int i = 0; i < defaultColumns.length; i++) {
            Column column = new Column();
            column.setName(defaultColumns[i]);
            column.setBoard(board);
            column.setOrderIndex(i);
            board.getColumns().add(column);
        }
        boardRepository.save(board);
    }
    
    private BoardResponse convertToResponse(Board board) {
        BoardResponse response = new BoardResponse();
        response.setId(board.getId());
        response.setName(board.getName());
        response.setDescription(board.getDescription());
        response.setOwnerId(board.getOwner().getId());
        response.setOwnerName(board.getOwner().getUsername());
        response.setCreatedAt(board.getCreatedAt());
        response.setUpdatedAt(board.getUpdatedAt());
        
        if (board.getColumns() != null) {
            response.setColumns(board.getColumns().stream()
                .map(col -> {
                    BoardResponse.ColumnResponse colResp = new BoardResponse.ColumnResponse();
                    colResp.setId(col.getId());
                    colResp.setName(col.getName());
                    colResp.setOrderIndex(col.getOrderIndex());
                    if (col.getTasks() != null) {
                        colResp.setTasks(col.getTasks().stream()
                            .map(TaskService::convertToResponse)
                            .collect(Collectors.toList()));
                    }
                    return colResp;
                })
                .collect(Collectors.toList()));
        }
        
        return response;
    }
}

