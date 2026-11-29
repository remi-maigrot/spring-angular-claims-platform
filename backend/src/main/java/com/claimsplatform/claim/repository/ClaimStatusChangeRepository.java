package com.claimsplatform.claim.repository;

import com.claimsplatform.claim.domain.ClaimStatusChange;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimStatusChangeRepository extends JpaRepository<ClaimStatusChange, Long> {

    @EntityGraph(attributePaths = "changedBy")
    List<ClaimStatusChange> findByClaimIdOrderByChangedAtAscIdAsc(long claimId);
}
