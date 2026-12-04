package com.reflect.reflect;

import java.util.List;
import java.util.UUID;

public record PartnerGoalProgress(UUID id, String title, GoalCategory category, String customCategory,
		GoalStatus status, long completedTasks, long totalTasks, List<PartnerTaskProgress> tasks) {
}
