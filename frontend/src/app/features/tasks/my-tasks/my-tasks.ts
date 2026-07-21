import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { apiErrorMessage } from '../../../core/models/api-error.model';
import {
  TASK_STATUSES,
  TASK_STATUS_LABELS,
  Task,
  TaskStatus,
} from '../../../core/models/task.model';
import { Tasks } from '../../../core/services/tasks';
import { StatusBadge } from '../../../shared/components/status-badge/status-badge';

@Component({
  selector: 'app-my-tasks',
  imports: [RouterLink, DatePipe, StatusBadge],
  templateUrl: './my-tasks.html',
  styleUrl: './my-tasks.scss',
})
export class MyTasks {
  private readonly tasksApi = inject(Tasks);

  protected readonly tasks = signal<Task[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly statuses = TASK_STATUSES;
  protected readonly statusLabels = TASK_STATUS_LABELS;

  constructor() {
    this.tasksApi.listMine().subscribe({
      next: (tasks) => {
        this.tasks.set(tasks);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(apiErrorMessage(error, 'Failed to load your tasks.'));
        this.loading.set(false);
      },
    });
  }

  protected onStatusChange(task: Task, event: Event): void {
    const status = (event.target as HTMLSelectElement).value as TaskStatus;
    if (status === task.status) {
      return;
    }
    this.tasksApi.updateStatus(task.id, status).subscribe({
      next: (updated) =>
        this.tasks.update((tasks) => tasks.map((t) => (t.id === updated.id ? updated : t))),
      error: (error: unknown) =>
        this.error.set(apiErrorMessage(error, 'Failed to update the status.')),
    });
  }
}
