import { Component, computed, input } from '@angular/core';

import { TASK_STATUS_LABELS, TaskStatus } from '../../../core/models/task.model';

const BADGE_CLASSES: Record<TaskStatus, string> = {
  PENDING: 'text-bg-warning',
  IN_PROGRESS: 'text-bg-info',
  COMPLETED: 'text-bg-success',
};

const ICONS: Record<TaskStatus, string> = {
  PENDING: 'bi-hourglass-split',
  IN_PROGRESS: 'bi-arrow-repeat',
  COMPLETED: 'bi-check-circle',
};

/** Status colors always come with an icon and label, never color alone. */
@Component({
  selector: 'app-status-badge',
  template: `<span class="badge" [class]="badgeClass()"
    ><i class="bi me-1" [class]="icon()" aria-hidden="true"></i>{{ label() }}</span
  >`,
})
export class StatusBadge {
  readonly status = input.required<TaskStatus>();

  protected readonly label = computed(() => TASK_STATUS_LABELS[this.status()]);
  protected readonly badgeClass = computed(() => BADGE_CLASSES[this.status()]);
  protected readonly icon = computed(() => ICONS[this.status()]);
}
