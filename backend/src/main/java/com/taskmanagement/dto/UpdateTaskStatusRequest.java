package com.taskmanagement.dto;

import com.taskmanagement.entity.TaskStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(
		@NotNull(message = "Status is required") TaskStatus status) {
}
