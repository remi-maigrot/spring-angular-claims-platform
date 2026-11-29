package com.claimsplatform.claim;

import static com.claimsplatform.claim.domain.ClaimStatus.ACCEPTED;
import static com.claimsplatform.claim.domain.ClaimStatus.CLOSED;
import static com.claimsplatform.claim.domain.ClaimStatus.DECLARED;
import static com.claimsplatform.claim.domain.ClaimStatus.DOCUMENTS_REQUESTED;
import static com.claimsplatform.claim.domain.ClaimStatus.INDEMNIFIED;
import static com.claimsplatform.claim.domain.ClaimStatus.REJECTED;
import static com.claimsplatform.claim.domain.ClaimStatus.UNDER_REVIEW;
import static org.assertj.core.api.Assertions.assertThat;

import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.claim.domain.TransitionOrigin;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ClaimStatusTest {

    private static final Map<ClaimStatus, Set<ClaimStatus>> EXPECTED_USER_TRANSITIONS = Map.of(
            DECLARED, EnumSet.of(UNDER_REVIEW),
            UNDER_REVIEW, EnumSet.of(DOCUMENTS_REQUESTED, ACCEPTED, REJECTED),
            DOCUMENTS_REQUESTED, EnumSet.of(UNDER_REVIEW),
            ACCEPTED, EnumSet.of(INDEMNIFIED),
            REJECTED, EnumSet.of(CLOSED),
            INDEMNIFIED, EnumSet.of(CLOSED),
            CLOSED, EnumSet.noneOf(ClaimStatus.class));

    static Stream<Arguments> everyPairOfStatuses() {
        return Stream.of(ClaimStatus.values())
                .flatMap(from -> Stream.of(ClaimStatus.values()).map(to -> Arguments.of(from, to)));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("everyPairOfStatuses")
    void userTransitionsFollowTheDocumentedLifeCycle(ClaimStatus from, ClaimStatus to) {
        boolean expected = EXPECTED_USER_TRANSITIONS.get(from).contains(to);

        assertThat(from.canTransitionTo(to, TransitionOrigin.USER)).isEqualTo(expected);
    }

    @Test
    void onlyTheSystemMayCloseAFileWaitingForDocuments() {
        assertThat(DOCUMENTS_REQUESTED.canTransitionTo(CLOSED, TransitionOrigin.SYSTEM))
                .isTrue();
        assertThat(DOCUMENTS_REQUESTED.canTransitionTo(CLOSED, TransitionOrigin.USER))
                .isFalse();
        assertThat(UNDER_REVIEW.canTransitionTo(CLOSED, TransitionOrigin.SYSTEM))
                .isFalse();
    }
}
