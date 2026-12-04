package com.reflect.reflect;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/goals")
public class GoalController {

	private final GoalService goalService;
	private final TaskService taskService;

	public GoalController(GoalService goalService, TaskService taskService) {
		this.goalService = goalService;
		this.taskService = taskService;
	}

	@GetMapping
	public List<GoalResponse> getGoals(@AuthenticationPrincipal Jwt jwt) {
		return goalService.getGoals(jwt);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public GoalResponse createGoal(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody GoalRequest request) {
		return goalService.createGoal(jwt, request);
	}

	@GetMapping("/{id}")
	public GoalResponse getGoal(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return goalService.getGoal(jwt, id);
	}

	@PutMapping("/{id}")
	public GoalResponse updateGoal(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
			@Valid @RequestBody GoalRequest request) {
		return goalService.updateGoal(jwt, id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteGoal(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		goalService.deleteGoal(jwt, id);
	}

	@GetMapping("/{id}/tasks")
	public List<TaskResponse> getTasks(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return taskService.getTasks(jwt, id);
	}

	@PostMapping("/{id}/tasks")
	@ResponseStatus(HttpStatus.CREATED)
	public TaskResponse createTask(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
			@Valid @RequestBody TaskRequest request) {
		return taskService.createTask(jwt, id, request);
	}
}
