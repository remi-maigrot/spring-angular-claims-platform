package com.claimsplatform.claim.web;

import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.claim.domain.TransitionOrigin;
import com.claimsplatform.user.web.UserReference;
import java.time.Instant;

public record StatusChangeResponse(
        ClaimStatus fromStatus,
        ClaimStatus toStatus,
        UserReference changedBy,
        TransitionOrigin origin,
        Instant changedAt,
        String comment) {}
