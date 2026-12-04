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

class TaskServiceTests {

	private final TaskRepository taskRepository = mock(TaskRepository.class);
	private final TaskCompletionRepository completionRepository = mock(TaskCompletionRepository.class);
	private final GoalService goalService = mock(GoalService.class);
	private final ProfileService profileService = mock(ProfileService.class);
	private final TaskService taskService = new TaskService(taskRepository, completionRepository, goalService,
			profileService);
	private final UUID currentUserId = UUID.randomUUID();
	private final Jwt currentUserJwt = Jwt.withTokenValue("token")
			.header("alg", "RS256")
			.subject(currentUserId.toString())
			.build();

	@Test
	void cannotEditAnotherStudentsTask() {
		when(profileService.getOrCreateProfile(currentUserJwt))
				.thenReturn(new Profile(currentUserId, "Current", "Student", "current@example.com", "Computing"));
		UUID anotherStudentsTaskId = UUID.randomUUID();
		when(taskRepository.findOwnedById(anotherStudentsTaskId, currentUserId)).thenReturn(Optional.empty());
		TaskRequest request = new TaskRequest("Do assignment", "", java.time.LocalDate.now());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> taskService.updateTask(currentUserJwt, anotherStudentsTaskId, request));

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
		verify(taskRepository).findOwnedById(anotherStudentsTaskId, currentUserId);
	}

	@Test
	void cannotViewAnotherStudentsTaskHistory() {
		when(profileService.getOrCreateProfile(currentUserJwt))
				.thenReturn(new Profile(currentUserId, "Current", "Student", "current@example.com", "Computing"));
		UUID anotherStudentsTaskId = UUID.randomUUID();
		when(taskRepository.findOwnedById(anotherStudentsTaskId, currentUserId)).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> taskService.getCompletionHistory(currentUserJwt, anotherStudentsTaskId));

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
	}
}
