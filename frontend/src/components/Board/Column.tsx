import React from 'react';
import { useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import { Column as ColumnType } from '../../types/board';
import { TaskCard } from './TaskCard';
import { SortableContext, verticalListSortingStrategy } from '@dnd-kit/sortable';

interface ColumnProps {
  column: ColumnType;
  boardId: number;
  onUpdate: () => void;
}

export const Column: React.FC<ColumnProps> = ({ column, boardId, onUpdate }) => {
  const { setNodeRef, transform, transition, isDragging } = useSortable({
    id: column.id,
    disabled: true, // Columns are not draggable
  });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
    opacity: isDragging ? 0.5 : 1,
  };

  const taskIds = column.tasks?.map((t) => t.id) || [];

  return (
    <div
      ref={setNodeRef}
      style={style}
      className="bg-white rounded-lg shadow-md p-4 w-80 flex-shrink-0"
    >
      <h2 className="text-xl font-semibold mb-4">{column.name}</h2>
      <div className="space-y-2 min-h-[200px]">
        <SortableContext items={taskIds} strategy={verticalListSortingStrategy}>
          {column.tasks?.map((task) => (
            <TaskCard key={task.id} task={task} />
          ))}
        </SortableContext>
      </div>
    </div>
  );
};

