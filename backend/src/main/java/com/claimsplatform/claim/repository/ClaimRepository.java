package com.claimsplatform.claim.repository;

import com.claimsplatform.claim.domain.Claim;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface ClaimRepository extends JpaRepository<Claim, Long>, JpaSpecificationExecutor<Claim> {

    @Override
    @EntityGraph(attributePaths = {"contract", "contract.holder", "assignedHandler", "approvalRequestedBy"})
    Page<Claim> findAll(Specification<Claim> specification, Pageable pageable);

    @EntityGraph(attributePaths = {"contract", "contract.holder", "assignedHandler", "approvalRequestedBy"})
    Optional<Claim> findWithContractById(long id);

    @Query(value = "select nextval('claim_reference_seq')", nativeQuery = true)
    long nextReferenceNumber();
}
