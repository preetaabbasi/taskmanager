import axios from 'axios';
import { Task, TaskRequest } from '../types/Task';

const API_BASE = '/api/tasks';

const api = axios.create({
  baseURL: '',
  headers: {
    'Content-Type': 'application/json',
  },
});

/** Retrieve all tasks with optional sorting and search */
export async function fetchTasks(sortBy?: string, search?: string): Promise<Task[]> {
  const params: Record<string, string> = {};
  if (sortBy && sortBy !== 'none') params.sortBy = sortBy;
  if (search) params.search = search;
  const response = await api.get<Task[]>(API_BASE, { params });
  return response.data;
}

/** Retrieve a single task by ID */
export async function fetchTaskById(id: number): Promise<Task> {
  const response = await api.get<Task>(`${API_BASE}/${id}`);
  return response.data;
}

/** Create a new task */
export async function createTask(task: TaskRequest): Promise<Task> {
  const response = await api.post<Task>(API_BASE, task);
  return response.data;
}

/** Update an existing task */
export async function updateTask(id: number, task: TaskRequest): Promise<Task> {
  const response = await api.put<Task>(`${API_BASE}/${id}`, task);
  return response.data;
}

/** Delete a task */
export async function deleteTask(id: number): Promise<void> {
  await api.delete(`${API_BASE}/${id}`);
}

