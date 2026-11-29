package com.claimsplatform.claim.repository;

import com.claimsplatform.claim.domain.Claim;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ClaimFollowUpRepository extends Repository<Claim, Long> {

    @Query("""
            select c.id from Claim c
            where c.status = com.claimsplatform.claim.domain.ClaimStatus.DOCUMENTS_REQUESTED
              and c.statusChangedAt <= :cutoff
            order by c.id
            """)
    List<Long> findWaitingForDocumentsSince(@Param("cutoff") Instant cutoff);

    @Query("""
            select c.id from Claim c
            where c.status = com.claimsplatform.claim.domain.ClaimStatus.DOCUMENTS_REQUESTED
              and c.statusChangedAt <= :cutoff
              and c.documentsReminderSentAt is null
            order by c.id
            """)
    List<Long> findDueForReminder(@Param("cutoff") Instant cutoff);
}
