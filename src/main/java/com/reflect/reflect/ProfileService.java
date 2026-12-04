package com.reflect.reflect;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@Service
public class ProfileService {

	private final ProfileRepository profileRepository;

	public ProfileService(ProfileRepository profileRepository) {
		this.profileRepository = profileRepository;
	}

	@Transactional
	public Profile getOrCreateProfile(Jwt jwt) {
		UUID profileId = getAuthenticatedUserId(jwt);
		return profileRepository.findById(profileId).orElseGet(() -> {
			Map<String, Object> metadata = jwt.getClaimAsMap("user_metadata");
			Profile profile = new Profile(profileId, metadataValue(metadata, "firstName"),
					metadataValue(metadata, "lastName"), jwt.getClaimAsString("email"),
					metadataValue(metadata, "programme"));
			return profileRepository.save(profile);
		});
	}

	public UUID getAuthenticatedUserId(Jwt jwt) {
		try {
			return UUID.fromString(jwt.getSubject());
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid authenticated user ID");
		}
	}

	private String metadataValue(Map<String, Object> metadata, String key) {
		if (metadata == null || metadata.get(key) == null) {
			return null;
		}
		return metadata.get(key).toString();
	}
}
