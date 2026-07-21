import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { apiErrorMessage } from '../../../core/models/api-error.model';
import {
  Role,
  STRONG_PASSWORD_MESSAGE,
  STRONG_PASSWORD_PATTERN,
} from '../../../core/models/user.model';
import { Users } from '../../../core/services/users';

@Component({
  selector: 'app-user-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './user-form.html',
  styleUrl: './user-form.scss',
})
export class UserForm implements OnInit {
  // route param; absent in create mode
  readonly id = input<string>();

  private readonly usersApi = inject(Users);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly router = inject(Router);

  protected readonly isEdit = computed(() => this.id() !== undefined);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly passwordHint = STRONG_PASSWORD_MESSAGE;
  protected readonly passwordVisible = signal(false);

  protected readonly form = this.formBuilder.group({
    username: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50)]],
    name: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    password: ['', [Validators.required, Validators.pattern(STRONG_PASSWORD_PATTERN)]],
    role: this.formBuilder.control<Role>('USER'),
    active: [true],
  });

  ngOnInit(): void {
    const id = this.id();
    if (id === undefined) {
      return;
    }
    // Username is immutable and passwords are not editable by admins.
    this.form.controls.username.disable();
    this.form.controls.password.disable();
    this.usersApi.get(Number(id)).subscribe({
      next: (user) =>
        this.form.patchValue({
          username: user.username,
          name: user.name,
          email: user.email,
          role: user.role,
          active: user.active,
        }),
      error: (error: unknown) => this.error.set(apiErrorMessage(error, 'Failed to load user.')),
    });
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { username, name, email, password, role, active } = this.form.getRawValue();
    const id = this.id();
    const request =
      id === undefined
        ? this.usersApi.create({ username, name, email, password, role, active })
        : this.usersApi.update(Number(id), { name, email, role, active });

    this.saving.set(true);
    this.error.set(null);
    request.subscribe({
      next: () => void this.router.navigate(['/admin/users']),
      error: (error: unknown) => {
        this.saving.set(false);
        this.error.set(apiErrorMessage(error, 'Failed to save user.'));
      },
    });
  }

  protected isInvalid(controlName: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[controlName];
    return control.invalid && control.touched;
  }
}
