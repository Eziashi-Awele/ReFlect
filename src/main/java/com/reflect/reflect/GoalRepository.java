package com.reflect.reflect;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GoalRepository extends JpaRepository<Goal, UUID> {

	List<Goal> findByProfileIdOrderByCreatedAtDesc(UUID profileId);

	List<Goal> findTop3ByProfileIdOrderByCreatedAtDesc(UUID profileId);

	Optional<Goal> findByIdAndProfileId(UUID goalId, UUID profileId);

	List<Goal> findByProfileIdAndStatusOrderByCreatedAtDesc(UUID profileId, GoalStatus status);
}
