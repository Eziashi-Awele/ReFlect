package com.reflect.reflect;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "goals")
public class Goal {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "profile_id", nullable = false)
	private Profile profile;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private GoalCategory category;

	@Column(name = "custom_category")
	private String customCategory;

	@Column(nullable = false)
	private String title;

	@Column(columnDefinition = "text")
	private String description;

	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;

	@Column(name = "target_date", nullable = false)
	private LocalDate targetDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private GoalStatus status;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	@OneToMany(mappedBy = "goal", cascade = CascadeType.REMOVE, orphanRemoval = true)
	private List<DailyTask> tasks = new ArrayList<>();

	protected Goal() {
	}

	public Goal(Profile profile, GoalRequest request) {
		this.profile = profile;
		updateFrom(request);
	}

	public void updateFrom(GoalRequest request) {
		category = request.category();
		customCategory = category == GoalCategory.CUSTOM ? request.customCategory().trim() : null;
		title = request.title().trim();
		description = request.description();
		startDate = request.startDate();
		targetDate = request.targetDate();
		status = request.status();
	}

	@PrePersist
	void setCreatedAt() {
		createdAt = Instant.now();
		updatedAt = createdAt;
	}

	@PreUpdate
	void setUpdatedAt() {
		updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public Profile getProfile() {
		return profile;
	}

	public GoalCategory getCategory() {
		return category;
	}

	public String getCustomCategory() {
		return customCategory;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public LocalDate getTargetDate() {
		return targetDate;
	}

	public GoalStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
