package com.reflect.reflect;

import java.time.Instant;
import java.util.UUID;

public record TaskCompletionResponse(UUID id, UUID taskId, Instant completedAt) {

	public static TaskCompletionResponse from(TaskCompletion completion) {
		return new TaskCompletionResponse(completion.getId(), completion.getTask().getId(),
				completion.getCompletedAt());
	}
}
