package com.claimsplatform.claim.web;

import com.claimsplatform.claim.domain.ClaimAction;
import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.claim.domain.ClaimType;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.user.web.UserReference;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record ClaimDetailResponse(
        Long id,
        String reference,
        ClaimStatus status,
        ClaimType type,
        LocalDate incidentDate,
        String description,
        BigDecimal estimatedAmount,
        Instant declaredAt,
        Instant statusChangedAt,
        Instant documentsReminderSentAt,
        ContractInfo contract,
        UserReference policyholder,
        UserReference assignedHandler,
        Decision decision,
        List<StatusChangeResponse> history,
        List<DocumentResponse> documents,
        Set<ClaimAction> allowedActions) {

    /** Amounts set by the handler; the indemnity is the assessed damage net of deductible, capped by the ceiling. */
    public record Decision(
            BigDecimal assessedAmount,
            BigDecimal indemnityAmount,
            UserReference approvalRequestedBy,
            Instant approvalRequestedAt,
            BigDecimal secondApprovalThreshold) {}

    public record ContractInfo(
            Long id,
            String contractNumber,
            ContractType type,
            String insuredObject,
            BigDecimal coverageCeiling,
            BigDecimal deductible) {}
}
