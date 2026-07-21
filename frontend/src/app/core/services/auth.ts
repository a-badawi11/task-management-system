import { HttpClient } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, finalize, share, tap } from 'rxjs';

import { environment } from '../../../environments/environment';
import { AuthResponse, LoginRequest } from '../models/auth.model';
import { User } from '../models/user.model';

const ACCESS_TOKEN_KEY = 'tm.accessToken';
const REFRESH_TOKEN_KEY = 'tm.refreshToken';
const USER_KEY = 'tm.user';

/**
 * Session state and auth API calls. The current user is exposed as a signal;
 * tokens live in localStorage so the session survives page reloads.
 */
@Service()
export class Auth {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly baseUrl = `${environment.apiUrl}/auth`;

  private readonly user = signal<User | null>(this.readStoredUser());
  readonly currentUser = this.user.asReadonly();
  readonly isAuthenticated = computed(() => this.user() !== null);
  readonly isAdmin = computed(() => this.user()?.role === 'ADMIN');

  /** Shared so concurrent 401s trigger a single refresh call. */
  private refreshInFlight: Observable<AuthResponse> | null = null;

  get accessToken(): string | null {
    return readItem(ACCESS_TOKEN_KEY);
  }

  private get refreshToken(): string | null {
    return readItem(REFRESH_TOKEN_KEY);
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/login`, credentials)
      .pipe(tap((response) => this.storeSession(response)));
  }

  refreshSession(): Observable<AuthResponse> {
    this.refreshInFlight ??= this.http
      .post<AuthResponse>(`${this.baseUrl}/refresh`, { refreshToken: this.refreshToken })
      .pipe(
        tap((response) => this.storeSession(response)),
        finalize(() => (this.refreshInFlight = null)),
        share(),
      );
    return this.refreshInFlight;
  }

  logout(): void {
    const refreshToken = this.refreshToken;
    if (refreshToken) {
      // Best effort: revoke server-side, but never block the local logout.
      this.http
        .post(`${this.baseUrl}/logout`, { refreshToken })
        .subscribe({ error: () => undefined });
    }
    this.clearSession();
    void this.router.navigate(['/login']);
  }

  clearSession(): void {
    removeItem(ACCESS_TOKEN_KEY);
    removeItem(REFRESH_TOKEN_KEY);
    removeItem(USER_KEY);
    this.user.set(null);
  }

  /** Landing page for the current role. */
  homeRoute(): string {
    return this.isAdmin() ? '/admin' : '/my-tasks';
  }

  /** Keeps the session's user in sync after profile updates. */
  updateStoredUser(user: User): void {
    writeItem(USER_KEY, JSON.stringify(user));
    this.user.set(user);
  }

  private storeSession(response: AuthResponse): void {
    writeItem(ACCESS_TOKEN_KEY, response.accessToken);
    writeItem(REFRESH_TOKEN_KEY, response.refreshToken);
    this.updateStoredUser(response.user);
  }

  private readStoredUser(): User | null {
    const raw = readItem(USER_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as User;
    } catch {
      return null;
    }
  }
}

/**
 * localStorage access that tolerates environments where storage is
 * unavailable or throws (tests, private browsing).
 */
function readItem(key: string): string | null {
  try {
    return localStorage.getItem(key);
  } catch {
    return null;
  }
}

function writeItem(key: string, value: string): void {
  try {
    localStorage.setItem(key, value);
  } catch {
    // Session simply won't survive a reload.
  }
}

function removeItem(key: string): void {
  try {
    localStorage.removeItem(key);
  } catch {
    // Nothing to remove.
  }
}
