package com.taskmanagement.dto;

import java.time.LocalDateTime;

import com.taskmanagement.entity.Comment;

public record CommentResponse(
		Long id,
		String content,
		Long authorId,
		String authorName,
		LocalDateTime createdAt) {

	public static CommentResponse from(Comment comment) {
		return new CommentResponse(comment.getId(), comment.getContent(), comment.getAuthor().getId(),
				comment.getAuthor().getName(), comment.getCreatedAt());
	}
}
