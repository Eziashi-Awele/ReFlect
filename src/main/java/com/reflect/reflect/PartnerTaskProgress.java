package com.reflect.reflect;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PartnerTaskProgress(UUID id, String title, LocalDate dueDate, boolean completed,
		Instant completedAt) {

	public static PartnerTaskProgress from(DailyTask task) {
		return new PartnerTaskProgress(task.getId(), task.getTitle(), task.getDueDate(), task.isCompleted(),
				task.getCompletedAt());
	}
}
