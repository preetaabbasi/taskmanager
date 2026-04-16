import { useState, useEffect, useCallback } from 'react';
import { Task, TaskRequest, SortField } from '../types/Task';
import * as taskApi from '../api/taskApi';

export function useTasks() {
  const [tasks, setTasks] = useState<Task[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [sortBy, setSortBy] = useState<SortField>('none');
  const [search, setSearch] = useState('');

  const loadTasks = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await taskApi.fetchTasks(
        sortBy !== 'none' ? sortBy : undefined,
        search || undefined
      );
      setTasks(data);
    } catch (err: any) {
      setError(err?.response?.data?.message || 'Failed to load tasks');
    } finally {
      setLoading(false);
    }
  }, [sortBy, search]);

  useEffect(() => {
    loadTasks();
  }, [loadTasks]);

  const addTask = async (request: TaskRequest) => {
    const created = await taskApi.createTask(request);
    setTasks((prev) => [...prev, created]);
    return created;
  };

  const editTask = async (id: number, request: TaskRequest) => {
    const updated = await taskApi.updateTask(id, request);
    setTasks((prev) => prev.map((t) => (t.id === id ? updated : t)));
    return updated;
  };

  const removeTask = async (id: number) => {
    await taskApi.deleteTask(id);
    setTasks((prev) => prev.filter((t) => t.id !== id));
  };

  return {
    tasks,
    loading,
    error,
    sortBy,
    setSortBy,
    search,
    setSearch,
    addTask,
    editTask,
    removeTask,
    reload: loadTasks,
  };
}

