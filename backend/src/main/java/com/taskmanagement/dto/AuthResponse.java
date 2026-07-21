package com.taskmanagement.dto;

public record AuthResponse(
		String accessToken,
		String refreshToken,
		UserResponse user) {
}
