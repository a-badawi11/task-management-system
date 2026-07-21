package com.taskmanagement.dto;

import com.taskmanagement.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
		@NotBlank(message = "Username is required") @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters") String username,
		@NotBlank(message = "Name is required") @Size(max = 100, message = "Name must be at most 100 characters") String name,
		@NotBlank(message = "Email is required") @Email(message = "Email must be a valid address") @Size(max = 255) String email,
		@NotBlank(message = "Password is required") @Pattern(regexp = ValidationPatterns.STRONG_PASSWORD, message = ValidationPatterns.STRONG_PASSWORD_MESSAGE) String password,
		@NotNull(message = "Role is required") Role role,
		@NotNull(message = "Status is required") Boolean active) {
}
