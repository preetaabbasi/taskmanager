import { useState } from 'react';
import { Task, TaskRequest, TaskStatus } from '../types/Task';

interface TaskItemProps {
  task: Task;
  onEdit: (task: Task) => void;
  onDelete: (id: number) => void;
  onStatusChange: (id: number, request: TaskRequest) => void;
}

const STATUS_COLORS: Record<TaskStatus, string> = {
  TODO: 'bg-yellow-100 text-yellow-800 border-yellow-300',
  IN_PROGRESS: 'bg-blue-100 text-blue-800 border-blue-300',
  DONE: 'bg-green-100 text-green-800 border-green-300',
};

const STATUS_LABELS: Record<TaskStatus, string> = {
  TODO: 'To Do',
  IN_PROGRESS: 'In Progress',
  DONE: 'Done',
};

export default function TaskItem({ task, onEdit, onDelete, onStatusChange }: TaskItemProps) {
  const [deleting, setDeleting] = useState(false);

  const handleStatusChange = (newStatus: TaskStatus) => {
    const request: TaskRequest = {
      title: task.title,
      description: task.description || '',
      status: newStatus,
      dueDate: task.dueDate || '',
    };
    onStatusChange(task.id, request);
  };

  const handleDelete = async () => {
    if (!confirm('Are you sure you want to delete this task?')) return;
    setDeleting(true);
    try {
      await onDelete(task.id);
    } finally {
      setDeleting(false);
    }
  };

  const formatDate = (date: string | null) => {
    if (!date) return '—';
    return new Date(date + 'T00:00:00').toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  };

  const isOverdue =
    task.dueDate && task.status !== 'DONE' && new Date(task.dueDate) < new Date();

  return (
    <div
      className={`bg-white rounded-xl shadow-sm border p-5 transition-all hover:shadow-md ${
        task.status === 'DONE' ? 'opacity-75' : ''
      }`}
    >
      <div className="flex items-start justify-between gap-3">
        <div className="flex-1 min-w-0">
          <h3
            className={`text-lg font-semibold ${
              task.status === 'DONE' ? 'line-through text-gray-500' : 'text-gray-800'
            }`}
          >
            {task.title}
          </h3>
          {task.description && (
            <p className="mt-1 text-sm text-gray-600 line-clamp-2">{task.description}</p>
          )}
          <div className="flex items-center gap-3 mt-3">
            <span className={`px-2 py-1 text-xs font-medium rounded-full border ${STATUS_COLORS[task.status]}`}>
              {STATUS_LABELS[task.status]}
            </span>
            <span className={`text-xs ${isOverdue ? 'text-red-600 font-semibold' : 'text-gray-500'}`}>
              {isOverdue ? '⚠ Overdue: ' : '📅 '}
              {formatDate(task.dueDate)}
            </span>
          </div>
        </div>

        {/* Status dropdown */}
        <select
          value={task.status}
          onChange={(e) => handleStatusChange(e.target.value as TaskStatus)}
          className="text-sm px-2 py-1 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        >
          <option value="TODO">To Do</option>
          <option value="IN_PROGRESS">In Progress</option>
          <option value="DONE">Done</option>
        </select>
      </div>

      {/* Action buttons */}
      <div className="flex gap-2 mt-4 pt-3 border-t border-gray-100">
        <button
          onClick={() => onEdit(task)}
          className="px-4 py-1.5 text-sm bg-indigo-50 text-indigo-700 rounded-lg hover:bg-indigo-100 transition-colors"
        >
          ✏️ Edit
        </button>
        <button
          onClick={handleDelete}
          disabled={deleting}
          className="px-4 py-1.5 text-sm bg-red-50 text-red-700 rounded-lg hover:bg-red-100 disabled:opacity-50 transition-colors"
        >
          {deleting ? 'Deleting...' : '🗑️ Delete'}
        </button>
      </div>
    </div>
  );
}

