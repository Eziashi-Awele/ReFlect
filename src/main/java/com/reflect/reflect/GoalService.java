package com.reflect.reflect;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class GoalService {

	private final GoalRepository goalRepository;
	private final ProfileService profileService;

	public GoalService(GoalRepository goalRepository, ProfileService profileService) {
		this.goalRepository = goalRepository;
		this.profileService = profileService;
	}

	@Transactional
	public List<GoalResponse> getGoals(Jwt jwt) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		return goalRepository.findByProfileIdOrderByCreatedAtDesc(profileId).stream()
				.map(GoalResponse::from)
				.toList();
	}

	@Transactional
	public GoalResponse createGoal(Jwt jwt, GoalRequest request) {
		validate(request);
		Profile profile = profileService.getOrCreateProfile(jwt);
		return GoalResponse.from(goalRepository.save(new Goal(profile, request)));
	}

	@Transactional
	public GoalResponse getGoal(Jwt jwt, UUID goalId) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		return GoalResponse.from(requireOwnedGoal(goalId, profileId));
	}

	@Transactional
	public GoalResponse updateGoal(Jwt jwt, UUID goalId, GoalRequest request) {
		validate(request);
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		Goal goal = requireOwnedGoal(goalId, profileId);
		goal.updateFrom(request);
		return GoalResponse.from(goalRepository.save(goal));
	}

	@Transactional
	public void deleteGoal(Jwt jwt, UUID goalId) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		goalRepository.delete(requireOwnedGoal(goalId, profileId));
	}

	@Transactional(readOnly = true)
	public Goal requireOwnedGoal(UUID goalId, UUID profileId) {
		return goalRepository.findByIdAndProfileId(goalId, profileId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Goal not found"));
	}

	private void validate(GoalRequest request) {
		if (request.targetDate().isBefore(request.startDate())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Target date cannot be before start date");
		}
		if (request.category() == GoalCategory.CUSTOM
				&& (request.customCategory() == null || request.customCategory().isBlank())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Custom category name is required");
		}
	}
}
