import { Task } from './task';

export interface Column {
  id: number;
  name: string;
  orderIndex: number;
  tasks?: Task[];
}

export interface Board {
  id: number;
  name: string;
  description?: string;
  ownerId: number;
  ownerName?: string;
  columns: Column[];
  createdAt: string;
  updatedAt: string;
}

