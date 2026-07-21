import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { Task, TaskComment, TaskPayload, TaskStatus } from '../models/task.model';

@Service()
export class Tasks {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/tasks`;

  listAll(): Observable<Task[]> {
    return this.http.post<Task[]>(`${this.baseUrl}/list`, {});
  }

  listMine(): Observable<Task[]> {
    return this.http.post<Task[]>(`${this.baseUrl}/my`, {});
  }

  get(id: number): Observable<Task> {
    return this.http.post<Task>(`${this.baseUrl}/${id}/get`, {});
  }

  create(payload: TaskPayload): Observable<Task> {
    return this.http.post<Task>(this.baseUrl, payload);
  }

  update(id: number, payload: TaskPayload): Observable<Task> {
    return this.http.post<Task>(`${this.baseUrl}/${id}/update`, payload);
  }

  updateStatus(id: number, status: TaskStatus): Observable<Task> {
    return this.http.post<Task>(`${this.baseUrl}/${id}/status`, { status });
  }

  delete(id: number): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${id}/delete`, {});
  }

  listComments(taskId: number): Observable<TaskComment[]> {
    return this.http.post<TaskComment[]>(`${this.baseUrl}/${taskId}/comments/list`, {});
  }

  addComment(taskId: number, content: string): Observable<TaskComment> {
    return this.http.post<TaskComment>(`${this.baseUrl}/${taskId}/comments`, { content });
  }
}
