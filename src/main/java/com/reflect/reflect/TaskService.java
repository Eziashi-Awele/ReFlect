package com.reflect.reflect;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

	private final TaskRepository taskRepository;
	private final TaskCompletionRepository completionRepository;
	private final GoalService goalService;
	private final ProfileService profileService;

	public TaskService(TaskRepository taskRepository, TaskCompletionRepository completionRepository,
			GoalService goalService, ProfileService profileService) {
		this.taskRepository = taskRepository;
		this.completionRepository = completionRepository;
		this.goalService = goalService;
		this.profileService = profileService;
	}

	@Transactional
	public List<TaskResponse> getTasks(Jwt jwt, UUID goalId) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		goalService.requireOwnedGoal(goalId, profileId);
		return taskRepository.findOwnedByGoalId(goalId, profileId).stream()
				.map(TaskResponse::from)
				.toList();
	}

	@Transactional
	public TaskResponse createTask(Jwt jwt, UUID goalId, TaskRequest request) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		Goal goal = goalService.requireOwnedGoal(goalId, profileId);
		return TaskResponse.from(taskRepository.save(new DailyTask(goal, request)));
	}

	@Transactional
	public TaskResponse updateTask(Jwt jwt, UUID taskId, TaskRequest request) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		DailyTask task = requireOwnedTask(taskId, profileId);
		task.updateFrom(request);
		return TaskResponse.from(taskRepository.save(task));
	}

	@Transactional
	public TaskResponse setCompleted(Jwt jwt, UUID taskId, boolean completed) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		DailyTask task = requireOwnedTask(taskId, profileId);
		if (completed && !task.isCompleted()) {
			task.setCompleted(true);
			taskRepository.save(task);
			completionRepository.save(new TaskCompletion(task));
		} else if (!completed && task.isCompleted()) {
			task.setCompleted(false);
			taskRepository.save(task);
		}
		return TaskResponse.from(task);
	}

	@Transactional
	public List<TaskCompletionResponse> getCompletionHistory(Jwt jwt, UUID taskId) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		requireOwnedTask(taskId, profileId);
		return completionRepository.findHistoryForOwnedTask(taskId, profileId).stream()
				.map(TaskCompletionResponse::from)
				.toList();
	}

	@Transactional
	public void deleteTask(Jwt jwt, UUID taskId) {
		UUID profileId = profileService.getOrCreateProfile(jwt).getId();
		taskRepository.delete(requireOwnedTask(taskId, profileId));
	}

	private DailyTask requireOwnedTask(UUID taskId, UUID profileId) {
		return taskRepository.findOwnedById(taskId, profileId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
	}
}
