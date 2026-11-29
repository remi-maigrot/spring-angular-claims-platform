package com.claimsplatform.claim.domain;

import com.claimsplatform.common.error.ConflictException;

public class InvalidClaimTransitionException extends ConflictException {

    public InvalidClaimTransitionException(ClaimStatus from, ClaimStatus to) {
        super("INVALID_STATUS_TRANSITION", "Transition interdite : %s vers %s.".formatted(from, to));
    }
}
