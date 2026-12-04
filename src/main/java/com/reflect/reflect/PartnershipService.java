package com.reflect.reflect;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PartnershipService {

	private static final List<PartnershipStatus> EXCLUDED_SEARCH_STATUSES =
			List.of(PartnershipStatus.PENDING, PartnershipStatus.ACCEPTED);

	private final ProfileService profileService;
	private final ProfileRepository profileRepository;
	private final PartnershipRequestRepository requestRepository;
	private final GoalRepository goalRepository;
	private final TaskRepository taskRepository;

	public PartnershipService(ProfileService profileService, ProfileRepository profileRepository,
			PartnershipRequestRepository requestRepository, GoalRepository goalRepository,
			TaskRepository taskRepository) {
		this.profileService = profileService;
		this.profileRepository = profileRepository;
		this.requestRepository = requestRepository;
		this.goalRepository = goalRepository;
		this.taskRepository = taskRepository;
	}

	@Transactional
	public List<PartnerResponse> search(Jwt jwt, String query) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		String search = query == null ? null : query.trim();
		return profileRepository.searchAvailablePartners(profileId, search, EXCLUDED_SEARCH_STATUSES,
				PageRequest.of(0, 20)).stream()
				.map(PartnerResponse::from)
				.toList();
	}

	@Transactional
	public PartnershipRequestResponse sendRequest(Jwt jwt, UUID recipientId) {
		Profile requester = profileService.getOrCreateProfile(jwt);
		if (requester.getId().equals(recipientId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot request yourself");
		}
		Profile recipient = profileRepository.findById(recipientId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
		if (!requestRepository.findExistingBetween(requester.getId(), recipientId, EXCLUDED_SEARCH_STATUSES).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A pending request or partnership already exists");
		}
		return PartnershipRequestResponse.from(requestRepository.save(new PartnershipRequest(requester, recipient)));
	}

	@Transactional
	public List<PartnershipRequestResponse> getIncomingRequests(Jwt jwt) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		return requestRepository.findByRecipientIdAndStatusOrderByCreatedAtDesc(profileId,
				PartnershipStatus.PENDING).stream()
				.map(PartnershipRequestResponse::from)
				.toList();
	}

	@Transactional
	public PartnershipRequestResponse respondToRequest(Jwt jwt, UUID requestId, boolean accept) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		PartnershipRequest request = requestRepository.findByIdAndRecipientIdAndStatus(requestId, profileId,
				PartnershipStatus.PENDING)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));
		request.respond(accept ? PartnershipStatus.ACCEPTED : PartnershipStatus.REJECTED);
		return PartnershipRequestResponse.from(requestRepository.save(request));
	}

	@Transactional
	public List<PartnerResponse> getPartners(Jwt jwt) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		return requestRepository.findAcceptedForProfile(profileId).stream()
				.map(request -> request.getRequester().getId().equals(profileId)
						? request.getRecipient()
						: request.getRequester())
				.map(PartnerResponse::from)
				.toList();
	}

	@Transactional
	public PartnerProgressResponse getPartnerProgress(Jwt jwt, UUID partnerId) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		if (profileId.equals(partnerId)
				|| requestRepository.findAcceptedBetween(profileId, partnerId).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Partner not found");
		}
		Profile partner = profileRepository.findById(partnerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partner not found"));
		List<Goal> goals = goalRepository.findByProfileIdOrderByCreatedAtDesc(partnerId);
		if (goals.isEmpty()) {
			return new PartnerProgressResponse(partnerId, partner.getFirstName(), partner.getLastName(), List.of());
		}

		List<UUID> goalIds = goals.stream().map(Goal::getId).toList();
		Map<UUID, List<DailyTask>> tasksByGoal = taskRepository.findByGoalIds(goalIds).stream()
				.collect(Collectors.groupingBy(task -> task.getGoal().getId()));
		List<PartnerGoalProgress> goalProgress = new ArrayList<>();
		for (Goal goal : goals) {
			List<DailyTask> tasks = tasksByGoal.getOrDefault(goal.getId(), List.of());
			long completedTasks = tasks.stream().filter(DailyTask::isCompleted).count();
			goalProgress.add(new PartnerGoalProgress(goal.getId(), goal.getTitle(), goal.getCategory(),
					goal.getCustomCategory(), goal.getStatus(), completedTasks, tasks.size(),
					tasks.stream().map(PartnerTaskProgress::from).toList()));
		}
		return new PartnerProgressResponse(partnerId, partner.getFirstName(), partner.getLastName(), goalProgress);
	}

	@Transactional
	public long countIncomingRequests(UUID profileId) {
		return requestRepository.countByRecipientIdAndStatus(profileId, PartnershipStatus.PENDING);
	}
}
