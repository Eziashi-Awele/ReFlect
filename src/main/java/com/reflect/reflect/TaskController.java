package com.reflect.reflect;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

	private final TaskService taskService;

	public TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@PutMapping("/{id}")
	public TaskResponse updateTask(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
			@Valid @RequestBody TaskRequest request) {
		return taskService.updateTask(jwt, id, request);
	}

	@PatchMapping("/{id}/complete")
	public TaskResponse setCompleted(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
			@Valid @RequestBody TaskCompletionRequest request) {
		return taskService.setCompleted(jwt, id, request.completed());
	}

	@GetMapping("/{id}/history")
	public List<TaskCompletionResponse> getHistory(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return taskService.getCompletionHistory(jwt, id);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteTask(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		taskService.deleteTask(jwt, id);
	}
}
