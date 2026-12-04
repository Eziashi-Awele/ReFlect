package com.reflect.reflect;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TaskResponse(
		UUID id,
		UUID goalId,
		String title,
		String description,
		LocalDate dueDate,
		boolean completed,
		Instant completedAt,
		Instant createdAt) {

	public static TaskResponse from(DailyTask task) {
		return new TaskResponse(task.getId(), task.getGoal().getId(), task.getTitle(), task.getDescription(),
				task.getDueDate(), task.isCompleted(), task.getCompletedAt(), task.getCreatedAt());
	}
}
