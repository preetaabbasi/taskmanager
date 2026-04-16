import { useState } from 'react';
import { Task, TaskRequest } from './types/Task';
import { useTasks } from './hooks/useTasks';
import TaskForm from './components/TaskForm';
import TaskList from './components/TaskList';

export default function App() {
  const {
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
  } = useTasks();

  const [showForm, setShowForm] = useState(false);
  const [editingTask, setEditingTask] = useState<Task | null>(null);

  const handleCreate = async (request: TaskRequest) => {
    await addTask(request);
    setShowForm(false);
  };

  const handleUpdate = async (request: TaskRequest) => {
    if (editingTask) {
      await editTask(editingTask.id, request);
      setEditingTask(null);
    }
  };

  const handleEdit = (task: Task) => {
    setEditingTask(task);
    setShowForm(false);
  };

  const handleDelete = async (id: number) => {
    await removeTask(id);
    if (editingTask?.id === id) {
      setEditingTask(null);
    }
  };

  const handleStatusChange = async (id: number, request: TaskRequest) => {
    await editTask(id, request);
  };

  const handleCancelEdit = () => {
    setEditingTask(null);
  };

  // Count stats
  const todoCount = tasks.filter((t) => t.status === 'TODO').length;
  const inProgressCount = tasks.filter((t) => t.status === 'IN_PROGRESS').length;
  const doneCount = tasks.filter((t) => t.status === 'DONE').length;

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100">
      {/* Header */}
      <header className="bg-white shadow-sm border-b">
        <div className="max-w-6xl mx-auto px-4 py-4 flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-800">📋 Task Manager</h1>
            <p className="text-sm text-gray-500">Manage your tasks efficiently</p>
          </div>
          <div className="flex gap-4 text-sm">
            <span className="px-3 py-1 bg-yellow-100 text-yellow-800 rounded-full font-medium">
              {todoCount} To Do
            </span>
            <span className="px-3 py-1 bg-blue-100 text-blue-800 rounded-full font-medium">
              {inProgressCount} In Progress
            </span>
            <span className="px-3 py-1 bg-green-100 text-green-800 rounded-full font-medium">
              {doneCount} Done
            </span>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-6xl mx-auto px-4 py-6">
        {/* Toggle Create Form Button */}
        {!editingTask && (
          <button
            onClick={() => setShowForm(!showForm)}
            className="mb-4 px-5 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500 transition-colors shadow-sm"
          >
            {showForm ? '✕ Close Form' : '＋ New Task'}
          </button>
        )}

        {/* Create Form */}
        {showForm && !editingTask && <TaskForm onSubmit={handleCreate} />}

        {/* Edit Form */}
        {editingTask && (
          <TaskForm
            onSubmit={handleUpdate}
            initialData={editingTask}
            onCancel={handleCancelEdit}
          />
        )}

        {/* Task List */}
        <TaskList
          tasks={tasks}
          loading={loading}
          error={error}
          sortBy={sortBy}
          search={search}
          onSortChange={setSortBy}
          onSearchChange={setSearch}
          onEdit={handleEdit}
          onDelete={handleDelete}
          onStatusChange={handleStatusChange}
        />
      </main>

      {/* Footer */}
      <footer className="text-center py-6 text-sm text-gray-400">
        Task Manager v1.0 — Built with Spring Boot + React + TypeScript
      </footer>
    </div>
  );
}

