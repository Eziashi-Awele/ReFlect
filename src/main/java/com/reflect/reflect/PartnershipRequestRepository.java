package com.reflect.reflect;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PartnershipRequestRepository extends JpaRepository<PartnershipRequest, UUID> {

	List<PartnershipRequest> findByRecipientIdAndStatusOrderByCreatedAtDesc(UUID recipientId,
			PartnershipStatus status);

	Optional<PartnershipRequest> findByIdAndRecipientIdAndStatus(UUID id, UUID recipientId,
			PartnershipStatus status);

	@Query("""
			select r from PartnershipRequest r
			where ((r.requester.id = :firstId and r.recipient.id = :secondId)
			    or (r.requester.id = :secondId and r.recipient.id = :firstId))
			  and r.status in :statuses
			""")
	List<PartnershipRequest> findExistingBetween(@Param("firstId") UUID firstId,
			@Param("secondId") UUID secondId, @Param("statuses") List<PartnershipStatus> statuses);

	@Query("""
			select r from PartnershipRequest r
			where r.status = com.reflect.reflect.PartnershipStatus.ACCEPTED
			  and (r.requester.id = :profileId or r.recipient.id = :profileId)
			order by r.respondedAt desc
			""")
	List<PartnershipRequest> findAcceptedForProfile(@Param("profileId") UUID profileId);

	@Query("""
			select r from PartnershipRequest r
			where r.status = com.reflect.reflect.PartnershipStatus.ACCEPTED
			  and ((r.requester.id = :firstId and r.recipient.id = :secondId)
			    or (r.requester.id = :secondId and r.recipient.id = :firstId))
			""")
	Optional<PartnershipRequest> findAcceptedBetween(@Param("firstId") UUID firstId,
			@Param("secondId") UUID secondId);

	long countByRecipientIdAndStatus(UUID recipientId, PartnershipStatus status);
}
