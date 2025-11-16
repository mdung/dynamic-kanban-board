package com.kanban.repository;

import com.kanban.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByColumnIdOrderByOrderIndexAsc(Long columnId);
    List<Task> findByAssigneeId(Long assigneeId);
    List<Task> findByDueDateBeforeAndProgressLessThan(LocalDate date, Integer progress);
    List<Task> findByBoardId(Long boardId);
    
    @Query("SELECT t FROM Task t WHERE t.column.board.id = :boardId")
    List<Task> findAllByBoardId(Long boardId);
}

