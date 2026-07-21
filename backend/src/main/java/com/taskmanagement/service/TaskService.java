package com.taskmanagement.service;

import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.dto.TaskRequest;
import com.taskmanagement.dto.TaskResponse;
import com.taskmanagement.entity.ActivityAction;
import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.entity.User;
import com.taskmanagement.exception.BusinessRuleException;
import com.taskmanagement.exception.ResourceNotFoundException;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.UserRepository;
import com.taskmanagement.security.AppUserPrincipal;

/**
 * Admin has full CRUD; users can only see their own tasks and update their
 * status. Enforced here, not just in the UI.
 */
@Service
public class TaskService {

	private final TaskRepository taskRepository;
	private final UserRepository userRepository;
	private final TaskAccessPolicy accessPolicy;
	private final ApplicationEventPublisher eventPublisher;

	public TaskService(TaskRepository taskRepository, UserRepository userRepository, TaskAccessPolicy accessPolicy,
			ApplicationEventPublisher eventPublisher) {
		this.taskRepository = taskRepository;
		this.userRepository = userRepository;
		this.accessPolicy = accessPolicy;
		this.eventPublisher = eventPublisher;
	}

	@Transactional(readOnly = true)
	public List<TaskResponse> listAll() {
		return taskRepository.findAllByOrderByDueDateAsc().stream().map(TaskResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public List<TaskResponse> listAssignedTo(AppUserPrincipal principal) {
		return taskRepository.findByAssigneeIdOrderByDueDateAsc(principal.getId()).stream()
				.map(TaskResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public TaskResponse get(Long id, AppUserPrincipal principal) {
		Task task = requireTask(id);
		accessPolicy.requireCanAccess(task, principal);
		return TaskResponse.from(task);
	}

	@Transactional
	public TaskResponse create(TaskRequest request, AppUserPrincipal actor) {
		User assignee = requireActiveAssignee(request.assigneeId());

		Task task = new Task();
		task.setTitle(request.title());
		task.setDescription(request.description());
		task.setAssignee(assignee);
		task.setStatus(request.status() != null ? request.status() : TaskStatus.PENDING);
		task.setDueDate(request.dueDate());
		taskRepository.save(task);

		eventPublisher.publishEvent(new ActivityEvent(actor.getId(), ActivityAction.TASK_CREATED,
				"Created task #%d \"%s\" assigned to %s".formatted(task.getId(), task.getTitle(),
						assignee.getUsername())));
		return TaskResponse.from(task);
	}

	@Transactional
	public TaskResponse update(Long id, TaskRequest request, AppUserPrincipal actor) {
		Task task = requireTask(id);
		User assignee = requireActiveAssignee(request.assigneeId());

		task.setTitle(request.title());
		task.setDescription(request.description());
		task.setAssignee(assignee);
		if (request.status() != null) {
			task.setStatus(request.status());
		}
		task.setDueDate(request.dueDate());

		eventPublisher.publishEvent(new ActivityEvent(actor.getId(), ActivityAction.TASK_UPDATED,
				"Updated task #%d \"%s\"".formatted(task.getId(), task.getTitle())));
		return TaskResponse.from(task);
	}

	@Transactional
	public TaskResponse updateStatus(Long id, TaskStatus status, AppUserPrincipal principal) {
		Task task = requireTask(id);
		accessPolicy.requireCanAccess(task, principal);

		TaskStatus previous = task.getStatus();
		if (previous != status) {
			task.setStatus(status);
			eventPublisher.publishEvent(new ActivityEvent(principal.getId(), ActivityAction.TASK_STATUS_UPDATED,
					"Task #%d status: %s -> %s".formatted(task.getId(), previous, status)));
		}
		return TaskResponse.from(task);
	}

	@Transactional
	public void delete(Long id, AppUserPrincipal actor) {
		Task task = requireTask(id);
		taskRepository.delete(task);
		eventPublisher.publishEvent(new ActivityEvent(actor.getId(), ActivityAction.TASK_DELETED,
				"Deleted task #%d \"%s\"".formatted(task.getId(), task.getTitle())));
	}

	private Task requireTask(Long id) {
		return taskRepository.findWithAssigneeById(id).orElseThrow(() -> new ResourceNotFoundException("Task", id));
	}

	private User requireActiveAssignee(Long userId) {
		return userRepository.findById(userId)
				.filter(User::isActive)
				.orElseThrow(() -> new BusinessRuleException("Assignee must be an existing active user"));
	}
}
