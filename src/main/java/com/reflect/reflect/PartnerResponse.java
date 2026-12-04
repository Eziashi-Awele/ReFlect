package com.reflect.reflect;

import java.util.UUID;

public record PartnerResponse(UUID id, String firstName, String lastName, String programme) {

	public static PartnerResponse from(Profile profile) {
		return new PartnerResponse(profile.getId(), profile.getFirstName(), profile.getLastName(),
				profile.getProgramme());
	}
}
