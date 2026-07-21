package com.taskmanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.dto.ActivityLogResponse;
import com.taskmanagement.repository.ActivityLogRepository;

@Service
public class ActivityLogService {

	private final ActivityLogRepository activityLogRepository;

	public ActivityLogService(ActivityLogRepository activityLogRepository) {
		this.activityLogRepository = activityLogRepository;
	}

	@Transactional(readOnly = true)
	public List<ActivityLogResponse> list() {
		return activityLogRepository.findAllByOrderByCreatedAtDesc().stream()
				.map(ActivityLogResponse::from).toList();
	}
}
