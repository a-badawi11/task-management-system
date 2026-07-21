package com.taskmanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
		@NotBlank(message = "Name is required") @Size(max = 100, message = "Name must be at most 100 characters") String name,
		@NotBlank(message = "Email is required") @Email(message = "Email must be a valid address") @Size(max = 255) String email) {
}
