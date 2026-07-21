export type ActivityAction =
  | 'LOGIN'
  | 'LOGOUT'
  | 'TASK_CREATED'
  | 'TASK_UPDATED'
  | 'TASK_STATUS_UPDATED'
  | 'TASK_DELETED'
  | 'USER_CREATED'
  | 'USER_UPDATED'
  | 'USER_DEACTIVATED';

export interface ActivityLog {
  id: number;
  action: ActivityAction;
  detail: string;
  actorName: string;
  actorUsername: string;
  createdAt: string;
}
