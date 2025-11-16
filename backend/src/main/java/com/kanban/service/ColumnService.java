package com.kanban.service;

import com.kanban.exception.ResourceNotFoundException;
import com.kanban.model.Board;
import com.kanban.model.Column;
import com.kanban.repository.BoardRepository;
import com.kanban.repository.ColumnRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ColumnService {
    @Autowired
    private ColumnRepository columnRepository;
    
    @Autowired
    private BoardRepository boardRepository;
    
    public List<Column> getColumnsByBoard(Long boardId) {
        return columnRepository.findByBoardIdOrderByOrderIndexAsc(boardId);
    }
    
    @Transactional
    public Column createColumn(Long boardId, String name, Integer orderIndex) {
        Board board = boardRepository.findById(boardId)
            .orElseThrow(() -> new ResourceNotFoundException("Board not found"));
        
        Column column = new Column();
        column.setName(name);
        column.setBoard(board);
        column.setOrderIndex(orderIndex != null ? orderIndex : 0);
        
        return columnRepository.save(column);
    }
    
    @Transactional
    public Column updateColumn(Long id, String name, Integer orderIndex) {
        Column column = columnRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Column not found"));
        
        if (name != null) column.setName(name);
        if (orderIndex != null) column.setOrderIndex(orderIndex);
        
        return columnRepository.save(column);
    }
    
    @Transactional
    public void deleteColumn(Long id) {
        Column column = columnRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Column not found"));
        columnRepository.delete(column);
    }
}

