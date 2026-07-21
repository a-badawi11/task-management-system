package com.taskmanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanagement.dto.TaskRequest;
import com.taskmanagement.dto.TaskResponse;
import com.taskmanagement.dto.UpdateTaskStatusRequest;
import com.taskmanagement.security.AppUserPrincipal;
import com.taskmanagement.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

	private final TaskService taskService;

	public TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@PostMapping("/list")
	@PreAuthorize("hasRole('ADMIN')")
	public List<TaskResponse> listAll() {
		return taskService.listAll();
	}

	@PostMapping("/my")
	public List<TaskResponse> listMine(@AuthenticationPrincipal AppUserPrincipal principal) {
		return taskService.listAssignedTo(principal);
	}

	@PostMapping("/{id}/get")
	public TaskResponse get(@PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal principal) {
		return taskService.get(id, principal);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public TaskResponse create(@Valid @RequestBody TaskRequest request,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		return taskService.create(request, principal);
	}

	@PostMapping("/{id}/update")
	@PreAuthorize("hasRole('ADMIN')")
	public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest request,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		return taskService.update(id, request, principal);
	}

	@PostMapping("/{id}/status")
	public TaskResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateTaskStatusRequest request,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		return taskService.updateStatus(id, request.status(), principal);
	}

	@PostMapping("/{id}/delete")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal principal) {
		taskService.delete(id, principal);
		return ResponseEntity.noContent().build();
	}
}
