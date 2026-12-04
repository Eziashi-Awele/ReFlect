package com.reflect.reflect;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "task_completions")
public class TaskCompletion {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "task_id", nullable = false)
	private DailyTask task;

	@Column(name = "completed_at", nullable = false, updatable = false)
	private Instant completedAt;

	protected TaskCompletion() {
	}

	public TaskCompletion(DailyTask task) {
		this.task = task;
	}

	@PrePersist
	void setCompletedAt() {
		if (completedAt == null) {
			completedAt = Instant.now();
		}
	}

	public UUID getId() {
		return id;
	}

	public DailyTask getTask() {
		return task;
	}

	public Instant getCompletedAt() {
		return completedAt;
	}
}
