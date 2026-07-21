import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { ChangePasswordPayload, UpdateProfilePayload, User } from '../models/user.model';

@Service()
export class Profile {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/profile`;

  get(): Observable<User> {
    return this.http.post<User>(`${this.baseUrl}/get`, {});
  }

  update(payload: UpdateProfilePayload): Observable<User> {
    return this.http.post<User>(`${this.baseUrl}/update`, payload);
  }

  changePassword(payload: ChangePasswordPayload): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/password`, payload);
  }
}
