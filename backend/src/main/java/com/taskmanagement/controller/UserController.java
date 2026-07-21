package com.taskmanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanagement.dto.CreateUserRequest;
import com.taskmanagement.dto.UpdateUserRequest;
import com.taskmanagement.dto.UserResponse;
import com.taskmanagement.entity.Role;
import com.taskmanagement.security.AppUserPrincipal;
import com.taskmanagement.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	public List<UserResponse> list(
			@RequestParam(required = false) String search,
			@RequestParam(required = false) Role role,
			@RequestParam(required = false) Boolean active) {
		return userService.list(search, role, active);
	}

	// active users only, for the task-assignment picker
	@PostMapping("/active")
	public List<UserResponse> listActive() {
		return userService.listActive();
	}

	@PostMapping("/{id}/get")
	public UserResponse get(@PathVariable Long id) {
		return userService.get(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse create(@Valid @RequestBody CreateUserRequest request,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		return userService.create(request, principal);
	}

	@PostMapping("/{id}/update")
	public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		return userService.update(id, request, principal);
	}

	@PostMapping("/{id}/deactivate")
	public ResponseEntity<Void> deactivate(@PathVariable Long id,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		userService.deactivate(id, principal);
		return ResponseEntity.noContent().build();
	}
}
