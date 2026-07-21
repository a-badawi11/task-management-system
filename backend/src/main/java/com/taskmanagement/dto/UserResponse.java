package com.taskmanagement.dto;

import java.time.LocalDateTime;

import com.taskmanagement.entity.Role;
import com.taskmanagement.entity.User;

public record UserResponse(
		Long id,
		String username,
		String name,
		String email,
		Role role,
		boolean active,
		LocalDateTime createdAt) {

	public static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getUsername(), user.getName(), user.getEmail(), user.getRole(),
				user.isActive(), user.getCreatedAt());
	}
}
