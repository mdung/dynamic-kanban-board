import React, { useEffect, useState } from 'react';
import { DndContext, DragEndEvent, DragOverlay, DragStartEvent } from '@dnd-kit/core';
import { SortableContext, horizontalListSortingStrategy } from '@dnd-kit/sortable';
import { Column } from './Column';
import { TaskCard } from './TaskCard';
import { Board as BoardType, Column as ColumnType } from '../../types/board';
import { Task } from '../../types/task';
import api from '../../services/api';

interface BoardProps {
  boardId: number;
}

export const Board: React.FC<BoardProps> = ({ boardId }) => {
  const [board, setBoard] = useState<BoardType | null>(null);
  const [activeTask, setActiveTask] = useState<Task | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadBoard();
  }, [boardId]);

  const loadBoard = async () => {
    try {
      const response = await api.get<BoardType>(`/boards/${boardId}`);
      setBoard(response.data);
    } catch (error) {
      console.error('Failed to load board:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleDragStart = (event: DragStartEvent) => {
    const { active } = event;
    const task = findTaskById(active.id as number);
    setActiveTask(task);
  };

  const handleDragEnd = async (event: DragEndEvent) => {
    const { active, over } = event;
    setActiveTask(null);

    if (!over || !board) return;

    const taskId = active.id as number;
    const targetColumnId = over.id as number;
    const task = findTaskById(taskId);

    if (!task || task.columnId === targetColumnId) return;

    try {
      await api.put(`/tasks/${taskId}/move`, {
        targetColumnId,
        newOrderIndex: 0,
      });
      loadBoard();
    } catch (error) {
      console.error('Failed to move task:', error);
    }
  };

  const findTaskById = (id: number): Task | null => {
    if (!board) return null;
    for (const column of board.columns) {
      const task = column.tasks?.find((t) => t.id === id);
      if (task) return task;
    }
    return null;
  };

  if (loading) {
    return <div className="p-8">Loading board...</div>;
  }

  if (!board) {
    return <div className="p-8">Board not found</div>;
  }

  const allTaskIds = board.columns.flatMap((col) => col.tasks?.map((t) => t.id) || []);

  return (
    <DndContext onDragStart={handleDragStart} onDragEnd={handleDragEnd}>
      <div className="p-6 bg-gray-100 min-h-screen">
        <h1 className="text-3xl font-bold mb-6">{board.name}</h1>
        <div className="flex gap-4 overflow-x-auto">
          <SortableContext items={board.columns.map((col) => col.id)} strategy={horizontalListSortingStrategy}>
            {board.columns.map((column) => (
              <Column key={column.id} column={column} boardId={boardId} onUpdate={loadBoard} />
            ))}
          </SortableContext>
        </div>
      </div>
      <DragOverlay>
        {activeTask ? <TaskCard task={activeTask} /> : null}
      </DragOverlay>
    </DndContext>
  );
};

