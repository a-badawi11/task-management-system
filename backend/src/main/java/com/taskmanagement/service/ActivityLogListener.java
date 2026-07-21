package com.taskmanagement.service;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.entity.ActivityLog;
import com.taskmanagement.repository.ActivityLogRepository;
import com.taskmanagement.repository.UserRepository;

@Component
public class ActivityLogListener {

	private final ActivityLogRepository activityLogRepository;
	private final UserRepository userRepository;

	public ActivityLogListener(ActivityLogRepository activityLogRepository, UserRepository userRepository) {
		this.activityLogRepository = activityLogRepository;
		this.userRepository = userRepository;
	}

	@EventListener
	@Transactional
	public void on(ActivityEvent event) {
		activityLogRepository.save(new ActivityLog(userRepository.getReferenceById(event.actorId()), event.action(),
				event.detail()));
	}
}
