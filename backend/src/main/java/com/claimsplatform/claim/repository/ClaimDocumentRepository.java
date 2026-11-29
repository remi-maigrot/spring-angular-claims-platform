package com.claimsplatform.claim.repository;

import com.claimsplatform.claim.domain.ClaimDocument;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, Long> {

    @EntityGraph(attributePaths = "uploadedBy")
    List<ClaimDocument> findByClaimIdOrderByUploadedAtAscIdAsc(long claimId);

    Optional<ClaimDocument> findByIdAndClaimId(long id, long claimId);
}
