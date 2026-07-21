import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { debounceTime } from 'rxjs';

import { apiErrorMessage } from '../../../core/models/api-error.model';
import { Role, User } from '../../../core/models/user.model';
import { Auth } from '../../../core/services/auth';
import { Users } from '../../../core/services/users';

@Component({
  selector: 'app-user-list',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './user-list.html',
  styleUrl: './user-list.scss',
})
export class UserList {
  private readonly usersApi = inject(Users);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly auth = inject(Auth);

  protected readonly users = signal<User[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  protected readonly filters = this.formBuilder.group({
    search: [''],
    role: [''],
    status: [''],
  });

  constructor() {
    this.filters.valueChanges
      .pipe(debounceTime(300), takeUntilDestroyed())
      .subscribe(() => this.load());
    this.load();
  }

  protected load(): void {
    const { search, role, status } = this.filters.getRawValue();
    this.loading.set(true);
    this.usersApi
      .list({
        search: search || undefined,
        role: (role || undefined) as Role | undefined,
        active: status === '' ? undefined : status === 'active',
      })
      .subscribe({
        next: (users) => {
          this.users.set(users);
          this.error.set(null);
          this.loading.set(false);
        },
        error: (error: unknown) => {
          this.error.set(apiErrorMessage(error, 'Failed to load users.'));
          this.loading.set(false);
        },
      });
  }

  protected deactivate(user: User): void {
    if (!window.confirm(`Deactivate ${user.name}? They will no longer be able to log in.`)) {
      return;
    }
    this.usersApi.deactivate(user.id).subscribe({
      next: () => this.load(),
      error: (error: unknown) =>
        this.error.set(apiErrorMessage(error, 'Failed to deactivate user.')),
    });
  }

  protected isSelf(user: User): boolean {
    return user.id === this.auth.currentUser()?.id;
  }
}
