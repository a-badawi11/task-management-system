package com.taskmanagement.exception;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;

/**
 * The error body returned by every failing API call.
 */
public record ApiError(
		Instant timestamp,
		int status,
		String error,
		String message,
		String path,
		List<FieldValidationError> fieldErrors) {

	public record FieldValidationError(String field, String message) {
	}

	public static ApiError of(HttpStatus status, String message, String path) {
		return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, path, null);
	}

	public static ApiError validation(String message, String path, List<FieldValidationError> fieldErrors) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, path, fieldErrors);
	}
}
