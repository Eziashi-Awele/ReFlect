package com.reflect.reflect;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record GoalResponse(
		UUID id,
		GoalCategory category,
		String customCategory,
		String title,
		String description,
		LocalDate startDate,
		LocalDate targetDate,
		GoalStatus status,
		Instant createdAt,
		Instant updatedAt) {

	public static GoalResponse from(Goal goal) {
		return new GoalResponse(goal.getId(), goal.getCategory(), goal.getCustomCategory(), goal.getTitle(),
				goal.getDescription(), goal.getStartDate(), goal.getTargetDate(), goal.getStatus(),
				goal.getCreatedAt(), goal.getUpdatedAt());
	}
}
