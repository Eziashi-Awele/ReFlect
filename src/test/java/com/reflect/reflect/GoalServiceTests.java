package com.reflect.reflect;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GoalServiceTests {

	private final GoalRepository goalRepository = mock(GoalRepository.class);
	private final ProfileService profileService = mock(ProfileService.class);
	private final GoalService goalService = new GoalService(goalRepository, profileService);
	private final UUID currentUserId = UUID.randomUUID();
	private final Jwt currentUserJwt = jwt(currentUserId);

	@Test
	void cannotReadAnotherStudentsGoal() {
		when(profileService.getOrCreateProfile(currentUserJwt))
				.thenReturn(new Profile(currentUserId, "Current", "Student", "current@example.com", "Computing"));
		UUID anotherStudentsGoalId = UUID.randomUUID();
		when(goalRepository.findByIdAndProfileId(anotherStudentsGoalId, currentUserId))
				.thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> goalService.getGoal(currentUserJwt, anotherStudentsGoalId));

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
		verify(goalRepository).findByIdAndProfileId(anotherStudentsGoalId, currentUserId);
	}

	@Test
	void cannotUpdateAnotherStudentsGoal() {
		when(profileService.getOrCreateProfile(currentUserJwt))
				.thenReturn(new Profile(currentUserId, "Current", "Student", "current@example.com", "Computing"));
		UUID anotherStudentsGoalId = UUID.randomUUID();
		when(goalRepository.findByIdAndProfileId(anotherStudentsGoalId, currentUserId))
				.thenReturn(Optional.empty());
		GoalRequest request = new GoalRequest(GoalCategory.ACADEMIC, null, "Study", "", java.time.LocalDate.now(),
				java.time.LocalDate.now().plusDays(1), GoalStatus.ACTIVE);

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> goalService.updateGoal(currentUserJwt, anotherStudentsGoalId, request));

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
	}

	private Jwt jwt(UUID userId) {
		return Jwt.withTokenValue("token").header("alg", "RS256").subject(userId.toString()).build();
	}
}
