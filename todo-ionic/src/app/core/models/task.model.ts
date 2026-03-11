export interface Category {
  id: string;
  name: string;
  color: string;
  createdAt: number;
}

export interface Task {
  id: string;
  title: string;
  description?: string;
  completed: boolean;
  categoryId: string | null;
  createdAt: number;
  updatedAt: number;
}

export type TaskFilter = 'all' | 'active' | 'completed';
