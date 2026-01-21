'use client';

import { Droppable } from '@hello-pangea/dnd';
import { ScrollArea } from '@/components/ui/scroll-area';
import { Button } from '@/components/ui/button';
import { Plus, MoreHorizontal } from 'lucide-react';
import { Column } from '@/types/kanban';
import { TaskCard } from './task-card';
import { cn } from '@/lib/utils';

interface KanbanColumnProps {
  column: Column;
  onAddTask?: (columnId: string) => void;
}

const columnColors: Record<string, string> = {
  todo: 'border-t-chart-5',
  'in-progress': 'border-t-chart-2',
  review: 'border-t-chart-3',
  done: 'border-t-chart-1',
};

export function KanbanColumn({ column, onAddTask }: KanbanColumnProps) {
  const colorClass = columnColors[column.id] || 'border-t-primary';

  return (
    <div
      className={cn(
        'flex flex-col w-80 shrink-0 bg-muted/30 rounded-lg border-t-4',
        colorClass
      )}
    >
      {/* Column Header */}
      <div className="p-3 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <h3 className="font-semibold text-sm">{column.title}</h3>
          <span className="text-xs text-muted-foreground bg-muted px-2 py-0.5 rounded-full">
            {column.tasks.length}
          </span>
        </div>
        <div className="flex items-center gap-1">
          <Button
            variant="ghost"
            size="icon"
            className="h-7 w-7"
            onClick={() => onAddTask?.(column.id)}
          >
            <Plus className="h-4 w-4" />
          </Button>
          <Button variant="ghost" size="icon" className="h-7 w-7">
            <MoreHorizontal className="h-4 w-4" />
          </Button>
        </div>
      </div>

      {/* Tasks List */}
      <Droppable droppableId={column.id}>
        {(provided, snapshot) => (
          <ScrollArea className="flex-1 px-3">
            <div
              ref={provided.innerRef}
              {...provided.droppableProps}
              className={cn(
                'min-h-[200px] pb-3 transition-colors duration-200 rounded-md',
                snapshot.isDraggingOver && 'bg-primary/5'
              )}
            >
              {column.tasks.map((task, index) => (
                <TaskCard key={task.id} task={task} index={index} />
              ))}
              {provided.placeholder}
            </div>
          </ScrollArea>
        )}
      </Droppable>
    </div>
  );
}
