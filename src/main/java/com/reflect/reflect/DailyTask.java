package com.reflect.reflect;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "daily_tasks")
public class DailyTask {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "goal_id", nullable = false)
	private Goal goal;

	@Column(nullable = false)
	private String title;

	@Column(columnDefinition = "text")
	private String description;

	@Column(name = "due_date", nullable = false)
	private LocalDate dueDate;

	@Column(nullable = false)
	private boolean completed;

	@Column(name = "completed_at")
	private Instant completedAt;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@OneToMany(mappedBy = "task", cascade = CascadeType.REMOVE, orphanRemoval = true)
	private List<TaskCompletion> completionHistory = new ArrayList<>();

	protected DailyTask() {
	}

	public DailyTask(Goal goal, TaskRequest request) {
		this.goal = goal;
		updateFrom(request);
	}

	public void updateFrom(TaskRequest request) {
		title = request.title().trim();
		description = request.description();
		dueDate = request.dueDate();
	}

	public void setCompleted(boolean completed) {
		this.completed = completed;
		this.completedAt = completed ? Instant.now() : null;
	}

	@PrePersist
	void setCreatedAt() {
		createdAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public Goal getGoal() {
		return goal;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public boolean isCompleted() {
		return completed;
	}

	public Instant getCompletedAt() {
		return completedAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
