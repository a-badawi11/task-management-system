package com.taskmanagement.dto;

import java.time.LocalDateTime;

import com.taskmanagement.entity.ActivityAction;
import com.taskmanagement.entity.ActivityLog;

public record ActivityLogResponse(
		Long id,
		ActivityAction action,
		String detail,
		String actorName,
		String actorUsername,
		LocalDateTime createdAt) {

	public static ActivityLogResponse from(ActivityLog log) {
		return new ActivityLogResponse(log.getId(), log.getAction(), log.getDetail(), log.getActor().getName(),
				log.getActor().getUsername(), log.getCreatedAt());
	}
}
