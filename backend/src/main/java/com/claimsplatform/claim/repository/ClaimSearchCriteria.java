package com.claimsplatform.claim.repository;

import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.claim.domain.ClaimType;
import com.claimsplatform.contract.domain.ContractType;
import java.time.LocalDate;
import java.util.Set;

/**
 * Filters of the claim list. {@code holderId} is never taken from the request: the service sets it for
 * policyholders so that they only ever see their own files.
 */
public record ClaimSearchCriteria(
        Long holderId,
        Set<ClaimStatus> statuses,
        ClaimType type,
        ContractType contractType,
        String reference,
        Long assignedHandlerId,
        boolean unassignedOnly,
        LocalDate declaredFrom,
        LocalDate declaredTo) {}
