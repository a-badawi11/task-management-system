package com.taskmanagement.dto;

public record StatisticsResponse(
		long totalUsers,
		long totalTasks,
		long pendingTasks,
		long inProgressTasks,
		long completedTasks) {
}
