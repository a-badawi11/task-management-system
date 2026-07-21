package com.taskmanagement.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.taskmanagement.entity.Task;
import com.taskmanagement.security.AppUserPrincipal;

/**
 * Single place for the task ownership rule: admins see every task, users
 * only the tasks assigned to them.
 */
@Component
public class TaskAccessPolicy {

	public void requireCanAccess(Task task, AppUserPrincipal principal) {
		if (!principal.isAdmin() && !task.getAssignee().getId().equals(principal.getId())) {
			throw new AccessDeniedException("You can only access tasks assigned to you");
		}
	}
}
