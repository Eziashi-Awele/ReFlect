package com.reflect.reflect;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<DailyTask, UUID> {

	@Query("select t from DailyTask t where t.goal.id = :goalId and t.goal.profile.id = :profileId order by t.dueDate, t.createdAt")
	List<DailyTask> findOwnedByGoalId(@Param("goalId") UUID goalId, @Param("profileId") UUID profileId);

	@Query("select t from DailyTask t where t.id = :taskId and t.goal.profile.id = :profileId")
	Optional<DailyTask> findOwnedById(@Param("taskId") UUID taskId, @Param("profileId") UUID profileId);

	@Query("select t from DailyTask t where t.goal.profile.id = :profileId and t.dueDate = :dueDate order by t.dueDate, t.createdAt")
	List<DailyTask> findOwnedDueOn(@Param("profileId") UUID profileId, @Param("dueDate") LocalDate dueDate);

	@Query("select t from DailyTask t where t.goal.profile.id = :profileId")
	List<DailyTask> findAllOwned(@Param("profileId") UUID profileId);

	@Query("select t from DailyTask t where t.goal.profile.id = :profileId and t.dueDate = :dueDate and t.completed = true")
	List<DailyTask> findCompletedOwnedDueOn(@Param("profileId") UUID profileId,
			@Param("dueDate") LocalDate dueDate);

	@Query("select t from DailyTask t where t.goal.id in :goalIds order by t.dueDate, t.createdAt")
	List<DailyTask> findByGoalIds(@Param("goalIds") List<UUID> goalIds);

	long countByGoalProfileIdAndCompletedTrue(UUID profileId);
}
