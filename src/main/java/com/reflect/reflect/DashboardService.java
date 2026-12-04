package com.reflect.reflect;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

	private final ProfileService profileService;
	private final GoalRepository goalRepository;
	private final TaskRepository taskRepository;
	private final PartnershipService partnershipService;

	public DashboardService(ProfileService profileService, GoalRepository goalRepository,
			TaskRepository taskRepository, PartnershipService partnershipService) {
		this.profileService = profileService;
		this.goalRepository = goalRepository;
		this.taskRepository = taskRepository;
		this.partnershipService = partnershipService;
	}

	@Transactional
	public DashboardResponse getDashboard(Jwt jwt) {
		Profile profile = profileService.getOrCreateProfile(jwt);
		List<Goal> activeGoals = goalRepository.findByProfileIdAndStatusOrderByCreatedAtDesc(profile.getId(),
				GoalStatus.ACTIVE);
		List<Goal> recentGoals = goalRepository.findTop3ByProfileIdOrderByCreatedAtDesc(profile.getId());
		List<DailyTask> todaysTasks = taskRepository.findOwnedDueOn(profile.getId(), LocalDate.now());
		long completedToday = todaysTasks.stream().filter(DailyTask::isCompleted).count();
		long outstandingToday = todaysTasks.size() - completedToday;
		double completionPercentage = todaysTasks.isEmpty()
				? 0
				: (double) completedToday / todaysTasks.size() * 100;

		return new DashboardResponse(
				ProfileResponse.from(profile),
				activeGoals.size(),
				todaysTasks.stream().map(TaskResponse::from).toList(),
				completedToday,
				outstandingToday,
				completionPercentage,
				recentGoals.stream().map(GoalResponse::from).toList(),
				partnershipService.getPartners(jwt),
				partnershipService.countIncomingRequests(profile.getId()));
	}
}
