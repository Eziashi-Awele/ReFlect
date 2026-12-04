package com.reflect.reflect;

import java.util.List;

public record DashboardResponse(
		ProfileResponse student,
		long activeGoalCount,
		List<TaskResponse> todaysTasks,
		long completedToday,
		long outstandingToday,
		double dailyCompletionPercentage,
		List<GoalResponse> recentGoals,
		List<PartnerResponse> partners,
		long incomingRequestCount) {
}
