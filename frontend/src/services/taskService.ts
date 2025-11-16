import api from './api';
import { Task, TaskCreateRequest, TaskUpdateRequest } from '../types/task';

export const taskService = {
  getTasksByColumn: async (columnId: number): Promise<Task[]> => {
    const response = await api.get<Task[]>(`/tasks/column/${columnId}`);
    return response.data;
  },

  getTaskById: async (id: number): Promise<Task> => {
    const response = await api.get<Task>(`/tasks/${id}`);
    return response.data;
  },

  createTask: async (task: TaskCreateRequest): Promise<Task> => {
    const response = await api.post<Task>('/tasks', task);
    return response.data;
  },

  updateTask: async (id: number, task: TaskUpdateRequest): Promise<Task> => {
    const response = await api.put<Task>(`/tasks/${id}`, task);
    return response.data;
  },

  moveTask: async (taskId: number, targetColumnId: number, newOrderIndex: number): Promise<Task> => {
    const response = await api.put<Task>(`/tasks/${taskId}/move`, {
      targetColumnId,
      newOrderIndex,
    });
    return response.data;
  },

  updateProgress: async (id: number, progress: number): Promise<Task> => {
    const response = await api.put<Task>(`/tasks/${id}/progress`, { progress });
    return response.data;
  },

  deleteTask: async (id: number): Promise<void> => {
    await api.delete(`/tasks/${id}`);
  },
};

