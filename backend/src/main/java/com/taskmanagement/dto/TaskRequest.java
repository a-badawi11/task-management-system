package com.taskmanagement.dto;

import java.time.LocalDate;

import com.taskmanagement.entity.TaskStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * A null status means PENDING on create and "keep the current status" on
 * update.
 */
public record TaskRequest(
		@NotBlank(message = "Title is required") @Size(max = 150, message = "Title must be at most 150 characters") String title,
		@Size(max = 4000, message = "Description must be at most 4000 characters") String description,
		@NotNull(message = "Assignee is required") Long assigneeId,
		TaskStatus status,
		@NotNull(message = "Due date is required") LocalDate dueDate) {
}
