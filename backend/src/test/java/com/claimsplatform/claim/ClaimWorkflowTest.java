package com.claimsplatform.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.claimsplatform.claim.domain.AcceptanceOutcome;
import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.claim.domain.ClaimType;
import com.claimsplatform.claim.domain.InvalidClaimTransitionException;
import com.claimsplatform.common.error.BusinessRuleException;
import com.claimsplatform.common.error.ConflictException;
import com.claimsplatform.common.error.ForbiddenOperationException;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.contract.domain.InsuranceContract;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.domain.Role;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ClaimWorkflowTest {

    private static final BigDecimal THRESHOLD = new BigDecimal("10000.00");
    private static final Instant T0 = Instant.parse("2026-11-02T09:00:00Z");

    private AppUser holder;
    private AppUser julien;
    private AppUser sophie;
    private Claim claim;

    @BeforeEach
    void setUp() {
        holder = user(1L, "Claire", "Dubois", Role.POLICYHOLDER);
        julien = user(2L, "Julien", "Mercier", Role.CLAIMS_HANDLER);
        sophie = user(3L, "Sophie", "Lambert", Role.CLAIMS_HANDLER);
        var contract = new InsuranceContract(
                "AUT-2026-000007",
                holder,
                ContractType.AUTO,
                "Tesla Model 3, HB-127-ZS",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31),
                new BigDecimal("45000.00"),
                new BigDecimal("500.00"));
        claim = Claim.declare(
                "SIN-2026-000100",
                contract,
                ClaimType.COLLISION,
                LocalDate.of(2026, 11, 1),
                "Collision à une intersection, face avant enfoncée.",
                new BigDecimal("19000.00"),
                holder,
                T0);
    }

    @Test
    void fullLifeCycleIsRecordedInTheHistory() {
        claim.assignTo(julien, T0.plusSeconds(60));
        claim.accept(julien, new BigDecimal("2500.00"), "Devis conforme.", THRESHOLD, T0.plusSeconds(120));
        claim.markIndemnified(julien, null, T0.plusSeconds(180));
        claim.close(julien, null, T0.plusSeconds(240));

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.CLOSED);
        assertThat(claim.getIndemnityAmount()).isEqualByComparingTo("2000.00");
        assertThat(claim.getStatusHistory())
                .extracting(change -> change.getFromStatus() + ">" + change.getToStatus())
                .containsExactly(
                        "null>DECLARED",
                        "DECLARED>UNDER_REVIEW",
                        "UNDER_REVIEW>ACCEPTED",
                        "ACCEPTED>INDEMNIFIED",
                        "INDEMNIFIED>CLOSED");
        assertThat(claim.getStatusHistory().get(2).getComment()).isEqualTo("Devis conforme.");
        assertThat(claim.getStatusHistory().get(2).getChangedBy()).isSameAs(julien);
    }

    @Test
    void forbiddenTransitionIsRejectedAndNotRecorded() {
        assertThatThrownBy(() -> claim.markIndemnified(julien, null, T0))
                .isInstanceOf(InvalidClaimTransitionException.class);
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.DECLARED);
        assertThat(claim.getStatusHistory()).hasSize(1);
    }

    @Test
    void claimCannotBeAssignedTwice() {
        claim.assignTo(julien, T0);

        assertThatThrownBy(() -> claim.assignTo(sophie, T0)).isInstanceOf(ConflictException.class);
    }

    @Test
    void indemnityAboveTheThresholdWaitsForASecondHandler() {
        claim.assignTo(julien, T0);

        AcceptanceOutcome outcome = claim.accept(julien, new BigDecimal("18500.00"), null, THRESHOLD, T0);

        assertThat(outcome).isEqualTo(AcceptanceOutcome.PENDING_SECOND_APPROVAL);
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
        assertThat(claim.getIndemnityAmount()).isEqualByComparingTo("18000.00");
        assertThat(claim.isAwaitingSecondApproval()).isTrue();
    }

    @Test
    void indemnityExactlyAtTheThresholdIsAcceptedDirectly() {
        claim.assignTo(julien, T0);

        AcceptanceOutcome outcome = claim.accept(julien, new BigDecimal("10500.00"), null, THRESHOLD, T0);

        assertThat(outcome).isEqualTo(AcceptanceOutcome.ACCEPTED);
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.ACCEPTED);
    }

    @Test
    void proposerCannotApproveTheirOwnAcceptance() {
        claim.assignTo(julien, T0);
        claim.accept(julien, new BigDecimal("18500.00"), null, THRESHOLD, T0);

        assertThatThrownBy(() -> claim.approveAcceptance(julien, null, T0))
                .isInstanceOf(ForbiddenOperationException.class);
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
    }

    @Test
    void secondHandlerApprovalAcceptsTheClaimAndTracesTheProposer() {
        claim.assignTo(julien, T0);
        claim.accept(julien, new BigDecimal("18500.00"), null, THRESHOLD, T0);

        claim.approveAcceptance(sophie, "Rapport d'expertise vérifié.", T0.plusSeconds(60));

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.ACCEPTED);
        assertThat(claim.isAwaitingSecondApproval()).isFalse();
        var last = claim.getStatusHistory().getLast();
        assertThat(last.getChangedBy()).isSameAs(sophie);
        assertThat(last.getComment()).contains("proposée par Julien Mercier").contains("Rapport d'expertise vérifié.");
    }

    @Test
    void requestingDocumentsDiscardsAPendingAcceptance() {
        claim.assignTo(julien, T0);
        claim.accept(julien, new BigDecimal("18500.00"), null, THRESHOLD, T0);

        claim.requestDocuments(julien, "Merci de joindre le rapport de police.", T0.plusSeconds(60));

        assertThat(claim.isAwaitingSecondApproval()).isFalse();
        assertThat(claim.getIndemnityAmount()).isNull();
    }

    @Test
    void policyholderMustAddADocumentBeforeAnsweringARequest() {
        claim.assignTo(julien, T0);
        claim.requestDocuments(julien, "Merci de joindre le constat.", T0.plusSeconds(60));

        assertThatThrownBy(() -> claim.submitRequestedDocuments(holder, null, T0.plusSeconds(120)))
                .isInstanceOfSatisfying(
                        BusinessRuleException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo("NO_NEW_DOCUMENT"));

        claim.attachDocument("constat.pdf", "application/pdf", 2048, "key", holder, T0.plusSeconds(180));
        claim.submitRequestedDocuments(holder, "Constat ajouté.", T0.plusSeconds(240));

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
    }

    private static AppUser user(long id, String firstName, String lastName, Role role) {
        var user = new AppUser(firstName.toLowerCase() + "@example.com", "{noop}x", firstName, lastName, role, T0);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
