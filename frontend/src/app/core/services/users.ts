import { HttpClient, HttpParams } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { CreateUserPayload, Role, UpdateUserPayload, User } from '../models/user.model';

export interface UserFilters {
  search?: string;
  role?: Role;
  active?: boolean;
}

@Service()
export class Users {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/users`;

  // the one GET in the API: search/filter via query params
  list(filters: UserFilters = {}): Observable<User[]> {
    let params = new HttpParams();
    if (filters.search) {
      params = params.set('search', filters.search);
    }
    if (filters.role) {
      params = params.set('role', filters.role);
    }
    if (filters.active !== undefined) {
      params = params.set('active', filters.active);
    }
    return this.http.get<User[]>(this.baseUrl, { params });
  }

  // active users only, for the task-assignment picker
  listActive(): Observable<User[]> {
    return this.http.post<User[]>(`${this.baseUrl}/active`, {});
  }

  get(id: number): Observable<User> {
    return this.http.post<User>(`${this.baseUrl}/${id}/get`, {});
  }

  create(payload: CreateUserPayload): Observable<User> {
    return this.http.post<User>(this.baseUrl, payload);
  }

  update(id: number, payload: UpdateUserPayload): Observable<User> {
    return this.http.post<User>(`${this.baseUrl}/${id}/update`, payload);
  }

  /** Soft delete: the backend deactivates the user. */
  deactivate(id: number): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${id}/deactivate`, {});
  }
}
