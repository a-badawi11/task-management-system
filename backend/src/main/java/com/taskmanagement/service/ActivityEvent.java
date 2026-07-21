package com.taskmanagement.service;

import com.taskmanagement.entity.ActivityAction;

/**
 * Domain event published by services when an auditable action happens.
 * A single listener persists these as activity-log rows, keeping audit
 * concerns out of business logic.
 */
public record ActivityEvent(Long actorId, ActivityAction action, String detail) {
}
