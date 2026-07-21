import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { apiErrorMessage } from '../../../core/models/api-error.model';
import {
  TASK_STATUSES,
  TASK_STATUS_LABELS,
  Task,
  TaskComment,
  TaskStatus,
} from '../../../core/models/task.model';
import { Auth } from '../../../core/services/auth';
import { Tasks } from '../../../core/services/tasks';
import { StatusBadge } from '../../../shared/components/status-badge/status-badge';

@Component({
  selector: 'app-task-details',
  imports: [ReactiveFormsModule, RouterLink, DatePipe, StatusBadge],
  templateUrl: './task-details.html',
  styleUrl: './task-details.scss',
})
export class TaskDetails implements OnInit {
  readonly id = input.required<string>();

  private readonly tasksApi = inject(Tasks);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly auth = inject(Auth);

  protected readonly task = signal<Task | null>(null);
  protected readonly comments = signal<TaskComment[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly postingComment = signal(false);
  protected readonly statuses = TASK_STATUSES;
  protected readonly statusLabels = TASK_STATUS_LABELS;

  protected readonly backLink = computed(() =>
    this.auth.isAdmin() ? '/admin/tasks' : '/my-tasks',
  );

  /** Only an admin or the task's assignee may change the status. */
  protected readonly canUpdateStatus = computed(() => {
    const task = this.task();
    return (
      task !== null && (this.auth.isAdmin() || task.assignee.id === this.auth.currentUser()?.id)
    );
  });

  protected readonly commentForm = this.formBuilder.group({
    content: ['', [Validators.required, Validators.maxLength(1000)]],
  });

  ngOnInit(): void {
    const id = Number(this.id());
    this.tasksApi.get(id).subscribe({
      next: (task) => {
        this.task.set(task);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(apiErrorMessage(error, 'Failed to load the task.'));
        this.loading.set(false);
      },
    });
    this.tasksApi.listComments(id).subscribe({
      next: (comments) => this.comments.set(comments),
      error: () => undefined, // The task error alert already covers access problems.
    });
  }

  protected onStatusChange(event: Event): void {
    const status = (event.target as HTMLSelectElement).value as TaskStatus;
    const task = this.task();
    if (!task || status === task.status) {
      return;
    }
    this.tasksApi.updateStatus(task.id, status).subscribe({
      next: (updated) => this.task.set(updated),
      error: (error: unknown) =>
        this.error.set(apiErrorMessage(error, 'Failed to update the status.')),
    });
  }

  protected addComment(): void {
    if (this.commentForm.invalid) {
      this.commentForm.markAllAsTouched();
      return;
    }
    const task = this.task();
    if (!task) {
      return;
    }

    this.postingComment.set(true);
    this.tasksApi.addComment(task.id, this.commentForm.getRawValue().content).subscribe({
      next: (comment) => {
        this.comments.update((comments) => [...comments, comment]);
        this.commentForm.reset({ content: '' });
        this.postingComment.set(false);
      },
      error: (error: unknown) => {
        this.error.set(apiErrorMessage(error, 'Failed to add the comment.'));
        this.postingComment.set(false);
      },
    });
  }
}
