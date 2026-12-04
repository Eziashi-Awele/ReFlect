package com.reflect.reflect;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {

	@Query("""
			select p from Profile p
			where p.id <> :profileId
			  and (:search is null or :search = ''
			       or lower(concat(coalesce(p.firstName, ''), concat(' ', coalesce(p.lastName, ''))))
			          like lower(concat(concat('%', :search), '%'))
			       or lower(coalesce(p.programme, '')) like lower(concat(concat('%', :search), '%')))
			  and not exists (
			      select r.id from PartnershipRequest r
			      where ((r.requester.id = p.id and r.recipient.id = :profileId)
			          or (r.requester.id = :profileId and r.recipient.id = p.id))
			        and r.status in :excludedStatuses
			  )
			order by p.firstName, p.lastName
			""")
	List<Profile> searchAvailablePartners(@Param("profileId") UUID profileId, @Param("search") String search,
			@Param("excludedStatuses") List<PartnershipStatus> excludedStatuses, Pageable pageable);
}
