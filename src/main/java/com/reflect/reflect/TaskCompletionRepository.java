package com.reflect.reflect;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TaskCompletionRepository extends JpaRepository<TaskCompletion, UUID> {

	@Query("select c from TaskCompletion c where c.task.id = :taskId and c.task.goal.profile.id = :profileId order by c.completedAt desc")
	List<TaskCompletion> findHistoryForOwnedTask(@Param("taskId") UUID taskId,
			@Param("profileId") UUID profileId);
}
