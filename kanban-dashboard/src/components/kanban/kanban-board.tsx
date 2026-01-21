'use client';

import { useState } from 'react';
import {
  DragDropContext,
  DropResult,
} from '@hello-pangea/dnd';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Plus, Layout } from 'lucide-react';
import { Board, Column, Task } from '@/types/kanban';
import { KanbanColumn } from './kanban-column';

// Demo data
const initialBoard: Board = {
  id: 'board-1',
  title: '项目看板',
  columns: [
    {
      id: 'todo',
      title: '待办事项',
      tasks: [
        {
          id: 'task-1',
          title: '设计系统架构',
          description: '完成整体系统架构设计，包括前后端分离方案',
          priority: 'high',
          tags: ['设计', '架构'],
          assignee: '张三',
          dueDate: '2025-01-25',
          createdAt: '2025-01-20',
        },
        {
          id: 'task-2',
          title: '编写 API 文档',
          description: '使用 Swagger 编写接口文档',
          priority: 'medium',
          tags: ['文档'],
          assignee: '李四',
          dueDate: '2025-01-28',
          createdAt: '2025-01-20',
        },
        {
          id: 'task-3',
          title: '配置 CI/CD',
          priority: 'low',
          tags: ['DevOps'],
          createdAt: '2025-01-20',
        },
      ],
    },
    {
      id: 'in-progress',
      title: '进行中',
      tasks: [
        {
          id: 'task-4',
          title: '实现用户认证模块',
          description: 'JWT Token 认证 + 刷新机制',
          priority: 'high',
          tags: ['后端', '安全'],
          assignee: '王五',
          dueDate: '2025-01-24',
          createdAt: '2025-01-18',
        },
        {
          id: 'task-5',
          title: '看板拖拽功能',
          description: '使用 @hello-pangea/dnd 实现拖拽',
          priority: 'medium',
          tags: ['前端'],
          assignee: '赵六',
          createdAt: '2025-01-19',
        },
      ],
    },
    {
      id: 'review',
      title: '待审核',
      tasks: [
        {
          id: 'task-6',
          title: '数据库表设计',
          description: '完成核心表设计并通过 DBA 审核',
          priority: 'medium',
          tags: ['数据库'],
          assignee: '张三',
          createdAt: '2025-01-15',
        },
      ],
    },
    {
      id: 'done',
      title: '已完成',
      tasks: [
        {
          id: 'task-7',
          title: '项目初始化',
          description: 'Next.js + Shadcn UI 项目搭建',
          priority: 'high',
          tags: ['前端'],
          assignee: '李四',
          createdAt: '2025-01-10',
        },
        {
          id: 'task-8',
          title: '需求分析',
          priority: 'high',
          tags: ['产品'],
          assignee: '产品经理',
          createdAt: '2025-01-08',
        },
      ],
    },
  ],
};

export function KanbanBoard() {
  const [board, setBoard] = useState<Board>(initialBoard);
  const [newTaskTitle, setNewTaskTitle] = useState('');
  const [newTaskDescription, setNewTaskDescription] = useState('');
  const [newTaskPriority, setNewTaskPriority] = useState<'low' | 'medium' | 'high'>('medium');
  const [dialogOpen, setDialogOpen] = useState(false);
  const [activeColumnId, setActiveColumnId] = useState<string>('todo');

  const handleDragEnd = (result: DropResult) => {
    const { source, destination } = result;

    // Dropped outside any droppable
    if (!destination) return;

    // Same position
    if (
      source.droppableId === destination.droppableId &&
      source.index === destination.index
    ) {
      return;
    }

    const newColumns = [...board.columns];
    const sourceColIndex = newColumns.findIndex(
      (col) => col.id === source.droppableId
    );
    const destColIndex = newColumns.findIndex(
      (col) => col.id === destination.droppableId
    );

    const sourceCol = newColumns[sourceColIndex];
    const destCol = newColumns[destColIndex];

    const [movedTask] = sourceCol.tasks.splice(source.index, 1);

    if (source.droppableId === destination.droppableId) {
      // Same column reorder
      sourceCol.tasks.splice(destination.index, 0, movedTask);
    } else {
      // Move to different column
      destCol.tasks.splice(destination.index, 0, movedTask);
    }

    setBoard({ ...board, columns: newColumns });
  };

  const handleAddTask = (columnId: string) => {
    setActiveColumnId(columnId);
    setDialogOpen(true);
  };

  const handleOpenDialog = () => {
    setActiveColumnId('todo'); // 默认添加到"待办事项"列
    setDialogOpen(true);
  };

  const handleCreateTask = () => {
    if (!newTaskTitle.trim()) return;

    const newTask: Task = {
      id: `task-${Date.now()}`,
      title: newTaskTitle,
      description: newTaskDescription || undefined,
      priority: newTaskPriority,
      createdAt: new Date().toISOString().split('T')[0],
    };

    const newColumns = board.columns.map((col) => {
      if (col.id === activeColumnId) {
        return { ...col, tasks: [newTask, ...col.tasks] }; // 添加到列顶部
      }
      return col;
    });

    setBoard({ ...board, columns: newColumns });
    // 重置表单
    setNewTaskTitle('');
    setNewTaskDescription('');
    setNewTaskPriority('medium');
    setDialogOpen(false);
  };

  return (
    <div className="h-screen flex flex-col bg-background">
      {/* Header */}
      <header className="border-b bg-card/50 backdrop-blur-sm sticky top-0 z-10">
        <div className="px-6 py-4 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-lg bg-primary/10 flex items-center justify-center">
              <Layout className="w-5 h-5 text-primary" />
            </div>
            <div>
              <h1 className="text-xl font-bold">{board.title}</h1>
              <p className="text-sm text-muted-foreground">
                共 {board.columns.reduce((acc, col) => acc + col.tasks.length, 0)} 个任务
              </p>
            </div>
          </div>

          <Dialog open={dialogOpen} onOpenChange={setDialogOpen}>
            <DialogTrigger asChild>
              <Button className="gap-2" onClick={handleOpenDialog}>
                <Plus className="w-4 h-4" />
                新建任务
              </Button>
            </DialogTrigger>
            <DialogContent className="sm:max-w-md">
              <DialogHeader>
                <DialogTitle>创建新任务</DialogTitle>
              </DialogHeader>
              <div className="space-y-4 pt-4">
                {/* 任务标题 */}
                <div className="space-y-2">
                  <label className="text-sm font-medium">任务标题 *</label>
                  <Input
                    placeholder="输入任务标题..."
                    value={newTaskTitle}
                    onChange={(e) => setNewTaskTitle(e.target.value)}
                    onKeyDown={(e) => e.key === 'Enter' && handleCreateTask()}
                  />
                </div>

                {/* 任务描述 */}
                <div className="space-y-2">
                  <label className="text-sm font-medium">描述（可选）</label>
                  <Input
                    placeholder="输入任务描述..."
                    value={newTaskDescription}
                    onChange={(e) => setNewTaskDescription(e.target.value)}
                  />
                </div>

                {/* 添加到哪一列 */}
                <div className="space-y-2">
                  <label className="text-sm font-medium">添加到</label>
                  <Select value={activeColumnId} onValueChange={setActiveColumnId}>
                    <SelectTrigger>
                      <SelectValue placeholder="选择列" />
                    </SelectTrigger>
                    <SelectContent>
                      {board.columns.map((col) => (
                        <SelectItem key={col.id} value={col.id}>
                          {col.title}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* 优先级 */}
                <div className="space-y-2">
                  <label className="text-sm font-medium">优先级</label>
                  <Select value={newTaskPriority} onValueChange={(v) => setNewTaskPriority(v as 'low' | 'medium' | 'high')}>
                    <SelectTrigger>
                      <SelectValue placeholder="选择优先级" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="low">低</SelectItem>
                      <SelectItem value="medium">中</SelectItem>
                      <SelectItem value="high">高</SelectItem>
                    </SelectContent>
                  </Select>
                </div>

                <div className="flex justify-end gap-2 pt-2">
                  <Button variant="outline" onClick={() => setDialogOpen(false)}>
                    取消
                  </Button>
                  <Button onClick={handleCreateTask} disabled={!newTaskTitle.trim()}>
                    创建
                  </Button>
                </div>
              </div>
            </DialogContent>
          </Dialog>
        </div>
      </header>

      {/* Board */}
      <main className="flex-1 overflow-x-auto p-6">
        <DragDropContext onDragEnd={handleDragEnd}>
          <div className="flex gap-4 h-full">
            {board.columns.map((column) => (
              <KanbanColumn
                key={column.id}
                column={column}
                onAddTask={handleAddTask}
              />
            ))}
          </div>
        </DragDropContext>
      </main>
    </div>
  );
}
