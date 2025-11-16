import React from 'react';
import { useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import { Task } from '../../types/task';

interface TaskCardProps {
  task: Task;
}

export const TaskCard: React.FC<TaskCardProps> = ({ task }) => {
  const { setNodeRef, attributes, listeners, transform, transition, isDragging } = useSortable({
    id: task.id,
  });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
    opacity: isDragging ? 0.5 : 1,
  };

  const getPriorityColor = (priority: Task['priority']) => {
    switch (priority) {
      case 'URGENT':
        return 'bg-red-500';
      case 'HIGH':
        return 'bg-orange-500';
      case 'MEDIUM':
        return 'bg-yellow-500';
      case 'LOW':
        return 'bg-green-500';
      default:
        return 'bg-gray-500';
    }
  };

  return (
    <div
      ref={setNodeRef}
      style={style}
      {...attributes}
      {...listeners}
      className="bg-white border border-gray-200 rounded-lg p-3 shadow-sm hover:shadow-md cursor-move"
    >
      <div className="flex items-start justify-between mb-2">
        <h3 className="font-semibold text-sm">{task.title}</h3>
        <span className={`w-3 h-3 rounded-full ${getPriorityColor(task.priority)}`} />
      </div>
      {task.description && (
        <p className="text-xs text-gray-600 mb-2 line-clamp-2">{task.description}</p>
      )}
      <div className="flex items-center justify-between text-xs text-gray-500">
        <span>Progress: {task.progress}%</span>
        {task.dueDate && (
          <span className={new Date(task.dueDate) < new Date() ? 'text-red-500' : ''}>
            {new Date(task.dueDate).toLocaleDateString()}
          </span>
        )}
      </div>
      {task.assigneeName && (
        <div className="mt-2 text-xs text-gray-500">Assignee: {task.assigneeName}</div>
      )}
    </div>
  );
};

