'use client';

import { Draggable } from '@hello-pangea/dnd';
import { Card, CardContent, CardHeader } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { Calendar, Flag } from 'lucide-react';
import { Task } from '@/types/kanban';
import { cn } from '@/lib/utils';

interface TaskCardProps {
  task: Task;
  index: number;
}

const priorityColors = {
  low: 'bg-chart-3/20 text-chart-3 border-chart-3/30',
  medium: 'bg-chart-2/20 text-chart-2 border-chart-2/30',
  high: 'bg-destructive/20 text-destructive border-destructive/30',
};

const priorityLabels = {
  low: '低',
  medium: '中',
  high: '高',
};

export function TaskCard({ task, index }: TaskCardProps) {
  return (
    <Draggable draggableId={task.id} index={index}>
      {(provided, snapshot) => (
        <Card
          ref={provided.innerRef}
          {...provided.draggableProps}
          {...provided.dragHandleProps}
          className={cn(
            'mb-3 cursor-grab active:cursor-grabbing transition-all duration-200',
            'hover:shadow-md hover:border-primary/30',
            snapshot.isDragging && 'shadow-lg rotate-2 scale-105'
          )}
        >
          <CardHeader className="p-3 pb-2">
            <div className="flex items-start justify-between gap-2">
              <h4 className="font-medium text-sm leading-tight">{task.title}</h4>
              <Badge
                variant="outline"
                className={cn('text-xs shrink-0', priorityColors[task.priority])}
              >
                <Flag className="w-3 h-3 mr-1" />
                {priorityLabels[task.priority]}
              </Badge>
            </div>
          </CardHeader>
          <CardContent className="p-3 pt-0">
            {task.description && (
              <p className="text-xs text-muted-foreground mb-3 line-clamp-2">
                {task.description}
              </p>
            )}

            {task.tags && task.tags.length > 0 && (
              <div className="flex flex-wrap gap-1 mb-3">
                {task.tags.map((tag) => (
                  <Badge
                    key={tag}
                    variant="secondary"
                    className="text-xs px-2 py-0"
                  >
                    {tag}
                  </Badge>
                ))}
              </div>
            )}

            <div className="flex items-center justify-between text-xs text-muted-foreground">
              {task.dueDate && (
                <div className="flex items-center gap-1">
                  <Calendar className="w-3 h-3" />
                  <span>{task.dueDate}</span>
                </div>
              )}
              {task.assignee && (
                <Avatar className="w-6 h-6">
                  <AvatarFallback className="text-xs bg-primary/10 text-primary">
                    {task.assignee.slice(0, 2).toUpperCase()}
                  </AvatarFallback>
                </Avatar>
              )}
            </div>
          </CardContent>
        </Card>
      )}
    </Draggable>
  );
}
