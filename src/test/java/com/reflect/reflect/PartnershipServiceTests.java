package com.reflect.reflect;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PartnershipServiceTests {

	private final ProfileService profileService = mock(ProfileService.class);
	private final ProfileRepository profileRepository = mock(ProfileRepository.class);
	private final PartnershipRequestRepository requestRepository = mock(PartnershipRequestRepository.class);
	private final GoalRepository goalRepository = mock(GoalRepository.class);
	private final TaskRepository taskRepository = mock(TaskRepository.class);
	private final PartnershipService partnershipService = new PartnershipService(profileService, profileRepository,
			requestRepository, goalRepository, taskRepository);
	private final UUID currentUserId = UUID.randomUUID();
	private final Profile currentUser = new Profile(currentUserId, "Current", "Student", "current@example.com",
			"Computing");
	private final Jwt currentUserJwt = Jwt.withTokenValue("token")
			.header("alg", "RS256")
			.subject(currentUserId.toString())
			.build();

	@Test
	void hidesProgressForStudentsWithoutAnAcceptedPartnership() {
		when(profileService.getOrCreateProfile(currentUserJwt)).thenReturn(currentUser);
		UUID unrelatedStudentId = UUID.randomUUID();
		when(requestRepository.findAcceptedBetween(currentUserId, unrelatedStudentId)).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> partnershipService.getPartnerProgress(currentUserJwt, unrelatedStudentId));

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
		verify(profileRepository, org.mockito.Mockito.never()).findById(unrelatedStudentId);
	}

	@Test
	void returnsProgressWhenPartnershipIsAccepted() {
		when(profileService.getOrCreateProfile(currentUserJwt)).thenReturn(currentUser);
		UUID partnerId = UUID.randomUUID();
		when(requestRepository.findAcceptedBetween(currentUserId, partnerId))
				.thenReturn(Optional.of(mock(PartnershipRequest.class)));
		when(profileRepository.findById(partnerId)).thenReturn(
				Optional.of(new Profile(partnerId, "Partner", "Student", "partner@example.com", "Physics")));
		when(goalRepository.findByProfileIdOrderByCreatedAtDesc(partnerId)).thenReturn(List.of());

		PartnerProgressResponse response = partnershipService.getPartnerProgress(currentUserJwt, partnerId);

		assertEquals(partnerId, response.partnerId());
		assertEquals("Partner", response.firstName());
		assertEquals(List.of(), response.goals());
	}

	@Test
	void rejectsRequestsToTheCurrentStudent() {
		when(profileService.getOrCreateProfile(currentUserJwt)).thenReturn(currentUser);

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> partnershipService.sendRequest(currentUserJwt, currentUserId));

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	@Test
	void preventsDuplicatePendingRequestsOrPartnerships() {
		when(profileService.getOrCreateProfile(currentUserJwt)).thenReturn(currentUser);
		UUID recipientId = UUID.randomUUID();
		Profile recipient = new Profile(recipientId, "Other", "Student", "other@example.com", "Physics");
		when(profileRepository.findById(recipientId)).thenReturn(Optional.of(recipient));
		when(requestRepository.findExistingBetween(currentUserId, recipientId,
				List.of(PartnershipStatus.PENDING, PartnershipStatus.ACCEPTED)))
				.thenReturn(List.of(mock(PartnershipRequest.class)));

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> partnershipService.sendRequest(currentUserJwt, recipientId));

		assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
	}

	@Test
	void onlyRecipientCanRespondToPendingRequest() {
		when(profileService.getOrCreateProfile(currentUserJwt)).thenReturn(currentUser);
		UUID requestId = UUID.randomUUID();
		when(requestRepository.findByIdAndRecipientIdAndStatus(requestId, currentUserId, PartnershipStatus.PENDING))
				.thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> partnershipService.respondToRequest(currentUserJwt, requestId, true));

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
	}
}
