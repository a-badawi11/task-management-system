package com.taskmanagement.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;

public record TaskResponse(
		Long id,
		String title,
		String description,
		TaskStatus status,
		LocalDate dueDate,
		UserResponse assignee,
		LocalDateTime createdAt,
		LocalDateTime updatedAt) {

	public static TaskResponse from(Task task) {
		return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(), task.getStatus(),
				task.getDueDate(), UserResponse.from(task.getAssignee()), task.getCreatedAt(), task.getUpdatedAt());
	}
}
