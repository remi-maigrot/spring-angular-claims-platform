package com.claimsplatform.claim.service;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.domain.ClaimAction;
import com.claimsplatform.claim.domain.ClaimDocument;
import com.claimsplatform.claim.domain.ClaimStatusChange;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** {@code internalView} is true for handlers: pending decisions are not shown to the policyholder. */
public record ClaimDetails(
        Claim claim,
        List<ClaimStatusChange> history,
        List<ClaimDocument> documents,
        Set<ClaimAction> allowedActions,
        BigDecimal secondApprovalThreshold,
        boolean internalView) {}
