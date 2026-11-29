package com.claimsplatform.claim.service;

import com.claimsplatform.claim.domain.ClaimType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DeclareClaimCommand(
        long contractId, ClaimType type, LocalDate incidentDate, String description, BigDecimal estimatedAmount) {}
