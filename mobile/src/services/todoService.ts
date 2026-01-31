import { todoApi } from '@/src/lib/api';
import { Todo, CreateTodoRequest, TodoStatus } from '@/src/types';

export const todoService = {
  getTodos: async (): Promise<Todo[]> => {
    const response = await todoApi.get<Todo[]>('/todos');
    return response.data;
  },

  getTodoById: async (id: string): Promise<Todo> => {
    const response = await todoApi.get<Todo>(`/todos/${id}`);
    return response.data;
  },

  createTodo: async (data: CreateTodoRequest): Promise<Todo> => {
    const response = await todoApi.post<Todo>('/todos', data);
    return response.data;
  },

  deleteTodo: async (id: string): Promise<void> => {
    await todoApi.delete(`/todos/${id}`);
  },

  markAsCompleted: async (id: string): Promise<Todo> => {
    const response = await todoApi.patch<Todo>(`/todos/${id}/complete`);
    return response.data;
  },

  getTodosByStatus: async (status: TodoStatus): Promise<Todo[]> => {
    const response = await todoApi.get<Todo[]>(`/todos/status/${status}`);
    return response.data;
  },
};
