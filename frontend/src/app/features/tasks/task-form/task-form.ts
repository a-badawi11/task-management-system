import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { apiErrorMessage } from '../../../core/models/api-error.model';
import { TASK_STATUSES, TASK_STATUS_LABELS, TaskStatus } from '../../../core/models/task.model';
import { User } from '../../../core/models/user.model';
import { Tasks } from '../../../core/services/tasks';
import { Users } from '../../../core/services/users';

@Component({
  selector: 'app-task-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './task-form.html',
  styleUrl: './task-form.scss',
})
export class TaskForm implements OnInit {
  readonly id = input<string>(); // route param, absent when creating

  private readonly tasksApi = inject(Tasks);
  private readonly usersApi = inject(Users);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly router = inject(Router);

  protected readonly isEdit = computed(() => this.id() !== undefined);
  protected readonly assignees = signal<User[]>([]);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly statuses = TASK_STATUSES;
  protected readonly statusLabels = TASK_STATUS_LABELS;

  protected readonly form = this.formBuilder.group({
    title: ['', [Validators.required, Validators.maxLength(150)]],
    description: ['', Validators.maxLength(4000)],
    assigneeId: this.formBuilder.control<number | null>(null, Validators.required),
    status: this.formBuilder.control<TaskStatus>('PENDING'),
    dueDate: ['', Validators.required],
  });

  ngOnInit(): void {
    this.usersApi.listActive().subscribe({
      next: (users) => this.assignees.set(users),
      error: (error: unknown) =>
        this.error.set(apiErrorMessage(error, 'Failed to load assignable users.')),
    });

    const id = this.id();
    if (id === undefined) {
      return;
    }
    this.tasksApi.get(Number(id)).subscribe({
      next: (task) =>
        this.form.patchValue({
          title: task.title,
          description: task.description ?? '',
          assigneeId: task.assignee.id,
          status: task.status,
          dueDate: task.dueDate,
        }),
      error: (error: unknown) => this.error.set(apiErrorMessage(error, 'Failed to load task.')),
    });
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { title, description, assigneeId, status, dueDate } = this.form.getRawValue();
    const payload = {
      title,
      description: description || null,
      assigneeId: assigneeId as number,
      status,
      dueDate,
    };
    const id = this.id();
    const request =
      id === undefined ? this.tasksApi.create(payload) : this.tasksApi.update(Number(id), payload);

    this.saving.set(true);
    this.error.set(null);
    request.subscribe({
      next: () => void this.router.navigate(['/admin/tasks']),
      error: (error: unknown) => {
        this.saving.set(false);
        this.error.set(apiErrorMessage(error, 'Failed to save task.'));
      },
    });
  }

  protected isInvalid(controlName: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[controlName];
    return control.invalid && control.touched;
  }
}
