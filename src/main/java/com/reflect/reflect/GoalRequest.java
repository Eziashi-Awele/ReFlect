package com.reflect.reflect;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record GoalRequest(
		@NotNull GoalCategory category,
		String customCategory,
		@NotBlank String title,
		String description,
		@NotNull LocalDate startDate,
		@NotNull LocalDate targetDate,
		@NotNull GoalStatus status) {
}
