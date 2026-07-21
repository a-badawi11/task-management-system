package com.taskmanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanagement.dto.CommentResponse;
import com.taskmanagement.dto.CreateCommentRequest;
import com.taskmanagement.security.AppUserPrincipal;
import com.taskmanagement.service.CommentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
public class CommentController {

	private final CommentService commentService;

	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	@PostMapping("/list")
	public List<CommentResponse> list(@PathVariable Long taskId,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		return commentService.listForTask(taskId, principal);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CommentResponse add(@PathVariable Long taskId, @Valid @RequestBody CreateCommentRequest request,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		return commentService.add(taskId, request, principal);
	}
}
