package com.claimsplatform.claim.web;

import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.claim.domain.ClaimType;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.user.web.UserReference;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ClaimSummaryResponse(
        Long id,
        String reference,
        ClaimStatus status,
        ClaimType type,
        String contractNumber,
        ContractType contractType,
        String insuredObject,
        UserReference policyholder,
        LocalDate incidentDate,
        Instant declaredAt,
        Instant statusChangedAt,
        BigDecimal estimatedAmount,
        BigDecimal indemnityAmount,
        boolean awaitingSecondApproval,
        UserReference assignedHandler) {}
