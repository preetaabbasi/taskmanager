import { Task, TaskRequest, SortField } from '../types/Task';
import TaskItem from './TaskItem';

interface TaskListProps {
  tasks: Task[];
  loading: boolean;
  error: string | null;
  sortBy: SortField;
  search: string;
  onSortChange: (sortBy: SortField) => void;
  onSearchChange: (search: string) => void;
  onEdit: (task: Task) => void;
  onDelete: (id: number) => void;
  onStatusChange: (id: number, request: TaskRequest) => void;
}

export default function TaskList({
  tasks,
  loading,
  error,
  sortBy,
  search,
  onSortChange,
  onSearchChange,
  onEdit,
  onDelete,
  onStatusChange,
}: TaskListProps) {
  return (
    <div>
      {/* Search & Sort Controls */}
      <div className="flex flex-col sm:flex-row gap-3 mb-6">
        <div className="flex-1">
          <input
            type="text"
            value={search}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder="🔍 Search tasks by title..."
            className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>
        <select
          value={sortBy}
          onChange={(e) => onSortChange(e.target.value as SortField)}
          className="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        >
          <option value="none">Sort: Default</option>
          <option value="status">Sort: By Status</option>
          <option value="dueDate">Sort: By Due Date</option>
        </select>
      </div>

      {/* Error State */}
      {error && (
        <div className="mb-4 p-4 bg-red-50 border border-red-200 text-red-700 rounded-lg">
          <p className="font-medium">Error</p>
          <p className="text-sm">{error}</p>
        </div>
      )}

      {/* Loading State */}
      {loading && (
        <div className="flex justify-center items-center py-12">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
          <span className="ml-3 text-gray-500">Loading tasks...</span>
        </div>
      )}

      {/* Empty State */}
      {!loading && !error && tasks.length === 0 && (
        <div className="text-center py-12">
          <p className="text-4xl mb-3">📋</p>
          <p className="text-gray-500 text-lg">No tasks found</p>
          <p className="text-gray-400 text-sm mt-1">
            {search ? 'Try a different search term' : 'Create your first task above!'}
          </p>
        </div>
      )}

      {/* Task Grid */}
      {!loading && tasks.length > 0 && (
        <div className="grid gap-4 grid-cols-1 md:grid-cols-2 lg:grid-cols-3">
          {tasks.map((task) => (
            <TaskItem
              key={task.id}
              task={task}
              onEdit={onEdit}
              onDelete={onDelete}
              onStatusChange={onStatusChange}
            />
          ))}
        </div>
      )}

      {/* Task Count */}
      {!loading && tasks.length > 0 && (
        <p className="mt-4 text-sm text-gray-400 text-center">
          Showing {tasks.length} task{tasks.length !== 1 ? 's' : ''}
        </p>
      )}
    </div>
  );
}

