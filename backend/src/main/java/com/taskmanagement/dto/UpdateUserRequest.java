package com.taskmanagement.dto;

import com.taskmanagement.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Usernames are immutable, so this deliberately has no username field.
 */
public record UpdateUserRequest(
		@NotBlank(message = "Name is required") @Size(max = 100, message = "Name must be at most 100 characters") String name,
		@NotBlank(message = "Email is required") @Email(message = "Email must be a valid address") @Size(max = 255) String email,
		@NotNull(message = "Role is required") Role role,
		@NotNull(message = "Status is required") Boolean active) {
}
