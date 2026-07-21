import { AbstractControl, ValidationErrors } from '@angular/forms';
import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { apiErrorMessage } from '../../../core/models/api-error.model';
import {
  STRONG_PASSWORD_MESSAGE,
  STRONG_PASSWORD_PATTERN,
  User,
} from '../../../core/models/user.model';
import { Auth } from '../../../core/services/auth';
import { Profile } from '../../../core/services/profile';

type PasswordField = 'currentPassword' | 'newPassword' | 'confirmPassword';

/** Cross-field check: newPassword and confirmPassword must match. */
function passwordsMatch(group: AbstractControl): ValidationErrors | null {
  const newPassword = group.get('newPassword')?.value;
  const confirmPassword = group.get('confirmPassword')?.value;
  return newPassword === confirmPassword ? null : { passwordMismatch: true };
}

@Component({
  selector: 'app-profile-page',
  imports: [ReactiveFormsModule],
  templateUrl: './profile-page.html',
  styleUrl: './profile-page.scss',
})
export class ProfilePage implements OnInit {
  private readonly profileApi = inject(Profile);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly auth = inject(Auth);

  protected readonly user = signal<User | null>(null);
  protected readonly passwordHint = STRONG_PASSWORD_MESSAGE;

  protected readonly profileSaving = signal(false);
  protected readonly profileError = signal<string | null>(null);
  protected readonly profileSaved = signal(false);

  protected readonly passwordSaving = signal(false);
  protected readonly passwordError = signal<string | null>(null);
  protected readonly passwordChanged = signal(false);

  private readonly visiblePasswords = signal<ReadonlySet<PasswordField>>(new Set());

  protected readonly profileForm = this.formBuilder.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
  });

  protected readonly passwordForm = this.formBuilder.group(
    {
      currentPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.pattern(STRONG_PASSWORD_PATTERN)]],
      confirmPassword: ['', Validators.required],
    },
    { validators: passwordsMatch },
  );

  ngOnInit(): void {
    this.profileApi.get().subscribe({
      next: (user) => {
        this.user.set(user);
        this.profileForm.patchValue({ name: user.name, email: user.email });
      },
      error: (error: unknown) =>
        this.profileError.set(apiErrorMessage(error, 'Failed to load your profile.')),
    });
  }

  protected saveProfile(): void {
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }

    this.profileSaving.set(true);
    this.profileError.set(null);
    this.profileSaved.set(false);
    this.profileApi.update(this.profileForm.getRawValue()).subscribe({
      next: (user) => {
        this.user.set(user);
        this.auth.updateStoredUser(user);
        this.profileSaving.set(false);
        this.profileSaved.set(true);
      },
      error: (error: unknown) => {
        this.profileSaving.set(false);
        this.profileError.set(apiErrorMessage(error, 'Failed to update your profile.'));
      },
    });
  }

  protected changePassword(): void {
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    const { currentPassword, newPassword } = this.passwordForm.getRawValue();
    this.passwordSaving.set(true);
    this.passwordError.set(null);
    this.profileApi.changePassword({ currentPassword, newPassword }).subscribe({
      next: () => {
        // Changing the password revokes all sessions server-side; send the
        // user back to login so the state is predictable.
        this.passwordChanged.set(true);
        setTimeout(() => this.auth.logout(), 1500);
      },
      error: (error: unknown) => {
        this.passwordSaving.set(false);
        this.passwordError.set(apiErrorMessage(error, 'Failed to change your password.'));
      },
    });
  }

  protected profileFieldInvalid(controlName: 'name' | 'email'): boolean {
    const control = this.profileForm.controls[controlName];
    return control.invalid && control.touched;
  }

  protected passwordFieldInvalid(
    controlName: 'currentPassword' | 'newPassword' | 'confirmPassword',
  ): boolean {
    const control = this.passwordForm.controls[controlName];
    return control.invalid && control.touched;
  }

  protected passwordVisible(field: PasswordField): boolean {
    return this.visiblePasswords().has(field);
  }

  protected togglePasswordVisibility(field: PasswordField): void {
    this.visiblePasswords.update((fields) => {
      const next = new Set(fields);
      if (!next.delete(field)) {
        next.add(field);
      }
      return next;
    });
  }

  protected passwordsMismatch(): boolean {
    return (
      this.passwordForm.hasError('passwordMismatch') &&
      this.passwordForm.controls.confirmPassword.touched
    );
  }
}
