package com.taskmanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.dto.CommentResponse;
import com.taskmanagement.dto.CreateCommentRequest;
import com.taskmanagement.entity.Comment;
import com.taskmanagement.entity.Task;
import com.taskmanagement.exception.ResourceNotFoundException;
import com.taskmanagement.repository.CommentRepository;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.UserRepository;
import com.taskmanagement.security.AppUserPrincipal;

/**
 * Commenting requires the same access as viewing the task: admin, or the
 * task's assignee.
 */
@Service
public class CommentService {

	private final CommentRepository commentRepository;
	private final TaskRepository taskRepository;
	private final UserRepository userRepository;
	private final TaskAccessPolicy accessPolicy;

	public CommentService(CommentRepository commentRepository, TaskRepository taskRepository,
			UserRepository userRepository, TaskAccessPolicy accessPolicy) {
		this.commentRepository = commentRepository;
		this.taskRepository = taskRepository;
		this.userRepository = userRepository;
		this.accessPolicy = accessPolicy;
	}

	@Transactional(readOnly = true)
	public List<CommentResponse> listForTask(Long taskId, AppUserPrincipal principal) {
		requireAccessibleTask(taskId, principal);
		return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
				.map(CommentResponse::from).toList();
	}

	@Transactional
	public CommentResponse add(Long taskId, CreateCommentRequest request, AppUserPrincipal principal) {
		Task task = requireAccessibleTask(taskId, principal);

		Comment comment = new Comment();
		comment.setTask(task);
		comment.setAuthor(userRepository.getReferenceById(principal.getId()));
		comment.setContent(request.content());
		commentRepository.save(comment);
		return CommentResponse.from(comment);
	}

	private Task requireAccessibleTask(Long taskId, AppUserPrincipal principal) {
		Task task = taskRepository.findWithAssigneeById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
		accessPolicy.requireCanAccess(task, principal);
		return task;
	}
}
