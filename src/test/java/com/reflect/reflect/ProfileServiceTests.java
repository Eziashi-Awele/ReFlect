package com.reflect.reflect;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProfileServiceTests {

	private final ProfileRepository profileRepository = mock(ProfileRepository.class);
	private final ProfileService profileService = new ProfileService(profileRepository);

	@Test
	void createsProfileFromAuthenticatedJwtSubjectAndMetadata() {
		UUID userId = UUID.randomUUID();
		Jwt jwt = jwt(userId, Map.of("firstName", "Ada", "lastName", "Lovelace", "programme", "Computing"));
		when(profileRepository.findById(userId)).thenReturn(Optional.empty());
		when(profileRepository.save(org.mockito.ArgumentMatchers.any(Profile.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		Profile profile = profileService.getOrCreateProfile(jwt);

		assertEquals(userId, profile.getId());
		assertEquals("Ada", profile.getFirstName());
		assertEquals("Lovelace", profile.getLastName());
		assertEquals("ada@example.com", profile.getEmail());
		assertEquals("Computing", profile.getProgramme());
		verify(profileRepository).save(profile);
	}

	@Test
	void reusesExistingProfile() {
		UUID userId = UUID.randomUUID();
		Profile existing = new Profile(userId, "Ada", "Lovelace", "ada@example.com", "Computing");
		when(profileRepository.findById(userId)).thenReturn(Optional.of(existing));

		assertSame(existing, profileService.getOrCreateProfile(jwt(userId, Map.of())));

		verify(profileRepository, never()).save(org.mockito.ArgumentMatchers.any(Profile.class));
	}

	@Test
	void rejectsMalformedJwtSubject() {
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "RS256")
				.subject("not-a-uuid")
				.build();

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> profileService.getOrCreateProfile(jwt));

		assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
	}

	private Jwt jwt(UUID userId, Map<String, Object> metadata) {
		return Jwt.withTokenValue("token")
				.header("alg", "RS256")
				.subject(userId.toString())
				.claim("email", "ada@example.com")
				.claim("user_metadata", metadata)
				.build();
	}
}
