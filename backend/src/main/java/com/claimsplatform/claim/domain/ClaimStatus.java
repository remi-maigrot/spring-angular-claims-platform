package com.claimsplatform.claim.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum ClaimStatus {
    DECLARED,
    UNDER_REVIEW,
    DOCUMENTS_REQUESTED,
    ACCEPTED,
    REJECTED,
    INDEMNIFIED,
    CLOSED;

    private static final Map<ClaimStatus, Set<ClaimStatus>> USER_TRANSITIONS = new EnumMap<>(ClaimStatus.class);
    private static final Map<ClaimStatus, Set<ClaimStatus>> SYSTEM_TRANSITIONS = new EnumMap<>(ClaimStatus.class);

    static {
        USER_TRANSITIONS.put(DECLARED, EnumSet.of(UNDER_REVIEW));
        USER_TRANSITIONS.put(UNDER_REVIEW, EnumSet.of(DOCUMENTS_REQUESTED, ACCEPTED, REJECTED));
        USER_TRANSITIONS.put(DOCUMENTS_REQUESTED, EnumSet.of(UNDER_REVIEW));
        USER_TRANSITIONS.put(ACCEPTED, EnumSet.of(INDEMNIFIED));
        USER_TRANSITIONS.put(REJECTED, EnumSet.of(CLOSED));
        USER_TRANSITIONS.put(INDEMNIFIED, EnumSet.of(CLOSED));
        // Only the nightly follow-up job may close a file whose requested documents never arrived.
        SYSTEM_TRANSITIONS.put(DOCUMENTS_REQUESTED, EnumSet.of(CLOSED));
    }

    public boolean canTransitionTo(ClaimStatus target, TransitionOrigin origin) {
        var allowed = origin == TransitionOrigin.SYSTEM ? SYSTEM_TRANSITIONS : USER_TRANSITIONS;
        return allowed.getOrDefault(this, Set.of()).contains(target);
    }

    /** Statuses in which the policyholder may still add supporting documents. */
    public boolean acceptsDocuments() {
        return this == DECLARED || this == UNDER_REVIEW || this == DOCUMENTS_REQUESTED;
    }
}
