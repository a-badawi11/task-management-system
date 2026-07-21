package com.taskmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.taskmanagement.entity.ActivityLog;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

	@EntityGraph(attributePaths = "actor")
	List<ActivityLog> findAllByOrderByCreatedAtDesc();
}
