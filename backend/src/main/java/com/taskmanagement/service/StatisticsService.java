package com.taskmanagement.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.dto.StatisticsResponse;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.UserRepository;

@Service
public class StatisticsService {

	private final UserRepository userRepository;
	private final TaskRepository taskRepository;

	public StatisticsService(UserRepository userRepository, TaskRepository taskRepository) {
		this.userRepository = userRepository;
		this.taskRepository = taskRepository;
	}

	@Transactional(readOnly = true)
	public StatisticsResponse summary() {
		return new StatisticsResponse(
				userRepository.count(),
				taskRepository.count(),
				taskRepository.countByStatus(TaskStatus.PENDING),
				taskRepository.countByStatus(TaskStatus.IN_PROGRESS),
				taskRepository.countByStatus(TaskStatus.COMPLETED));
	}
}
