import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { apiErrorMessage } from '../../../core/models/api-error.model';
import { Task } from '../../../core/models/task.model';
import { Tasks } from '../../../core/services/tasks';
import { StatusBadge } from '../../../shared/components/status-badge/status-badge';

@Component({
  selector: 'app-task-list',
  imports: [RouterLink, DatePipe, StatusBadge],
  templateUrl: './task-list.html',
  styleUrl: './task-list.scss',
})
export class TaskList {
  private readonly tasksApi = inject(Tasks);

  protected readonly tasks = signal<Task[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.tasksApi.listAll().subscribe({
      next: (tasks) => {
        this.tasks.set(tasks);
        this.error.set(null);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(apiErrorMessage(error, 'Failed to load tasks.'));
        this.loading.set(false);
      },
    });
  }

  protected delete(task: Task): void {
    if (!window.confirm(`Delete task "${task.title}"? Its comments will be removed as well.`)) {
      return;
    }
    this.tasksApi.delete(task.id).subscribe({
      next: () => this.load(),
      error: (error: unknown) => this.error.set(apiErrorMessage(error, 'Failed to delete task.')),
    });
  }
}
