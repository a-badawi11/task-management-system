import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { ActivityLog } from '../models/activity-log.model';

@Service()
export class ActivityLogs {
  private readonly http = inject(HttpClient);

  list(): Observable<ActivityLog[]> {
    return this.http.post<ActivityLog[]>(`${environment.apiUrl}/activity-logs`, {});
  }
}
