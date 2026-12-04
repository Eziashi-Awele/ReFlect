package com.reflect.reflect;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DashboardServiceTests {

	private final ProfileService profileService = mock(ProfileService.class);
	private final GoalRepository goalRepository = mock(GoalRepository.class);
	private final TaskRepository taskRepository = mock(TaskRepository.class);
	private final PartnershipService partnershipService = mock(PartnershipService.class);
	private final DashboardService dashboardService = new DashboardService(profileService, goalRepository,
			taskRepository, partnershipService);

	@Test
	void dashboardUsesBackendDataAndZeroesForNoTasks() {
		UUID profileId = UUID.randomUUID();
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "RS256").subject(profileId.toString()).build();
		Profile profile = new Profile(profileId, "Ada", "Lovelace", "ada@example.com", "Computing");
		when(profileService.getOrCreateProfile(jwt)).thenReturn(profile);
		when(goalRepository.findByProfileIdAndStatusOrderByCreatedAtDesc(profileId, GoalStatus.ACTIVE))
				.thenReturn(List.of());
		when(goalRepository.findTop3ByProfileIdOrderByCreatedAtDesc(profileId)).thenReturn(List.of());
		when(taskRepository.findOwnedDueOn(org.mockito.ArgumentMatchers.eq(profileId),
				org.mockito.ArgumentMatchers.any())).thenReturn(List.of());
		when(partnershipService.getPartners(jwt)).thenReturn(List.of());
		when(partnershipService.countIncomingRequests(profileId)).thenReturn(0L);

		DashboardResponse response = dashboardService.getDashboard(jwt);

		assertEquals("Ada", response.student().firstName());
		assertEquals(0, response.activeGoalCount());
		assertEquals(0, response.completedToday());
		assertEquals(0, response.outstandingToday());
		assertEquals(0, response.dailyCompletionPercentage());
	}

	@Test
	void dashboardCalculatesCompletedAndOutstandingTasks() {
		UUID profileId = UUID.randomUUID();
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "RS256").subject(profileId.toString()).build();
		Profile profile = new Profile(profileId, "Ada", "Lovelace", "ada@example.com", "Computing");
		when(profileService.getOrCreateProfile(jwt)).thenReturn(profile);
		when(goalRepository.findByProfileIdAndStatusOrderByCreatedAtDesc(profileId, GoalStatus.ACTIVE))
				.thenReturn(List.of());
		when(goalRepository.findTop3ByProfileIdOrderByCreatedAtDesc(profileId)).thenReturn(List.of());
		Goal goal = new Goal(profile, new GoalRequest(GoalCategory.ACADEMIC, null, "Study", null,
				LocalDate.now(), LocalDate.now().plusDays(1), GoalStatus.ACTIVE));
		DailyTask completedTask = new DailyTask(goal, new TaskRequest("Read", null, LocalDate.now()));
		completedTask.setCompleted(true);
		DailyTask outstandingTask = new DailyTask(goal, new TaskRequest("Review", null, LocalDate.now()));
		when(taskRepository.findOwnedDueOn(profileId, LocalDate.now()))
				.thenReturn(List.of(completedTask, outstandingTask));
		when(partnershipService.getPartners(jwt)).thenReturn(List.of());
		when(partnershipService.countIncomingRequests(profileId)).thenReturn(0L);

		DashboardResponse response = dashboardService.getDashboard(jwt);

		assertEquals(1, response.completedToday());
		assertEquals(1, response.outstandingToday());
		assertEquals(50, response.dailyCompletionPercentage());
	}
}
