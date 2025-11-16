export interface Task {
  id: number;
  title: string;
  description?: string;
  columnId: number;
  columnName?: string;
  assigneeId?: number;
  assigneeName?: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
  dueDate?: string;
  progress: number;
  tags?: string[];
  orderIndex: number;
  createdAt: string;
  updatedAt: string;
}

export interface TaskCreateRequest {
  title: string;
  description?: string;
  columnId: number;
  assigneeId?: number;
  priority?: Task['priority'];
  dueDate?: string;
  tags?: string[];
}

export interface TaskUpdateRequest {
  title?: string;
  description?: string;
  assigneeId?: number;
  priority?: Task['priority'];
  dueDate?: string;
  progress?: number;
  tags?: string[];
}

