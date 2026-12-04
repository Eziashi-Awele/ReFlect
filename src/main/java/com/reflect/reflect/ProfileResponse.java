package com.reflect.reflect;

import java.time.Instant;
import java.util.UUID;

public record ProfileResponse(UUID id, String firstName, String lastName, String email, String programme,
		Instant createdAt) {

	public static ProfileResponse from(Profile profile) {
		return new ProfileResponse(profile.getId(), profile.getFirstName(), profile.getLastName(), profile.getEmail(),
				profile.getProgramme(), profile.getCreatedAt());
	}
}
