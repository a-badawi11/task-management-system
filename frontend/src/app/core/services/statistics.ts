import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { Statistics as StatisticsModel } from '../models/statistics.model';

@Service()
export class Statistics {
  private readonly http = inject(HttpClient);

  summary(): Observable<StatisticsModel> {
    return this.http.post<StatisticsModel>(`${environment.apiUrl}/statistics`, {});
  }
}
