package com.reflect.reflect;

import java.util.UUID;

public record RegisterResponse(UUID id, String firstName, String lastName, String email, String programme) {

	public static RegisterResponse from(User user) {
		return new RegisterResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
				user.getProgramme());
	}
}
