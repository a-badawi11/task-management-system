import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ActivityLog } from '../../../core/models/activity-log.model';
import { apiErrorMessage } from '../../../core/models/api-error.model';
import { Statistics as StatisticsModel } from '../../../core/models/statistics.model';
import { ActivityLogs } from '../../../core/services/activity-logs';
import { Statistics } from '../../../core/services/statistics';

@Component({
  selector: 'app-admin-dashboard',
  imports: [RouterLink, DatePipe],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.scss',
})
export class AdminDashboard {
  private readonly statisticsApi = inject(Statistics);
  private readonly activityLogsApi = inject(ActivityLogs);

  protected readonly stats = signal<StatisticsModel | null>(null);
  protected readonly logs = signal<ActivityLog[]>([]);
  protected readonly error = signal<string | null>(null);

  /** Share of tasks per status, for the visible progress breakdown. */
  protected readonly taskShare = computed(() => {
    const stats = this.stats();
    if (!stats || stats.totalTasks === 0) {
      return { completed: 0, inProgress: 0, pending: 0 };
    }
    return {
      completed: (stats.completedTasks / stats.totalTasks) * 100,
      inProgress: (stats.inProgressTasks / stats.totalTasks) * 100,
      pending: (stats.pendingTasks / stats.totalTasks) * 100,
    };
  });

  constructor() {
    this.statisticsApi.summary().subscribe({
      next: (stats) => this.stats.set(stats),
      error: (error: unknown) =>
        this.error.set(apiErrorMessage(error, 'Failed to load statistics.')),
    });
    this.activityLogsApi.list().subscribe({
      next: (logs) => this.logs.set(logs),
      error: (error: unknown) =>
        this.error.set(apiErrorMessage(error, 'Failed to load the activity log.')),
    });
  }
}
