/** Task status enum matching the backend */
export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'DONE';

/** Task response from the API */
export interface Task {
  id: number;
  title: string;
  description: string | null;
  status: TaskStatus;
  dueDate: string | null;
}

/** Task request payload for create/update */
export interface TaskRequest {
  title: string;
  description: string;
  status: TaskStatus;
  dueDate: string;
}

/** Validation error response from the API */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message?: string;
  fieldErrors?: Record<string, string>;
}

/** Sort options */
export type SortField = 'none' | 'status' | 'dueDate';

