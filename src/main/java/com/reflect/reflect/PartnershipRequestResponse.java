package com.reflect.reflect;

import java.time.Instant;
import java.util.UUID;

public record PartnershipRequestResponse(UUID id, UUID requesterId, String firstName, String lastName,
		String programme, PartnershipStatus status, Instant createdAt) {

	public static PartnershipRequestResponse from(PartnershipRequest request) {
		Profile requester = request.getRequester();
		return new PartnershipRequestResponse(request.getId(), requester.getId(), requester.getFirstName(),
				requester.getLastName(), requester.getProgramme(), request.getStatus(), request.getCreatedAt());
	}
}
