package com.taskmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;

public interface TaskRepository extends JpaRepository<Task, Long> {

	@EntityGraph(attributePaths = "assignee")
	List<Task> findAllByOrderByDueDateAsc();

	@EntityGraph(attributePaths = "assignee")
	List<Task> findByAssigneeIdOrderByDueDateAsc(Long assigneeId);

	@EntityGraph(attributePaths = "assignee")
	Optional<Task> findWithAssigneeById(Long id);

	long countByStatus(TaskStatus status);
}
