package com.claimsplatform.claim.service;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Indemnities strictly above the threshold require a second handler's approval. */
@Validated
@ConfigurationProperties(prefix = "claims.approval")
public record ClaimWorkflowProperties(
        @NotNull @PositiveOrZero BigDecimal secondApprovalThreshold) {}
