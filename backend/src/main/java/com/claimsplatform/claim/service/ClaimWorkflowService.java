package com.claimsplatform.claim.service;

import com.claimsplatform.claim.domain.AcceptanceOutcome;
import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.common.error.ForbiddenOperationException;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.service.UserQueryService;
import java.math.BigDecimal;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler and policyholder decisions on a claim. Who may act is checked here; whether the transition is legal
 * is checked by the {@link Claim} aggregate.
 */
@Service
@Transactional
public class ClaimWorkflowService {

    private static final Logger log = LoggerFactory.getLogger(ClaimWorkflowService.class);

    private final ClaimAccessService accessService;
    private final UserQueryService userQueryService;
    private final ClaimWorkflowProperties properties;
    private final Clock clock;

    public ClaimWorkflowService(
            ClaimAccessService accessService,
            UserQueryService userQueryService,
            ClaimWorkflowProperties properties,
            Clock clock) {
        this.accessService = accessService;
        this.userQueryService = userQueryService;
        this.properties = properties;
        this.clock = clock;
    }

    public void assignToMe(long claimId, AuthenticatedUser handler) {
        Claim claim = accessService.loadForRead(claimId, handler);
        claim.assignTo(userQueryService.getById(handler.id()), clock.instant());
        log.info("Claim {} assigned to handler {}", claim.getReference(), handler.id());
    }

    public void requestDocuments(long claimId, AuthenticatedUser handler, String comment) {
        Claim claim = loadAssigned(claimId, handler);
        claim.requestDocuments(actor(handler), comment, clock.instant());
    }

    public void submitRequestedDocuments(long claimId, AuthenticatedUser policyholder, String comment) {
        Claim claim = accessService.loadOwnedBy(claimId, policyholder);
        claim.submitRequestedDocuments(actor(policyholder), comment, clock.instant());
    }

    public AcceptanceOutcome accept(
            long claimId, AuthenticatedUser handler, BigDecimal assessedAmount, String comment) {
        Claim claim = loadAssigned(claimId, handler);
        AcceptanceOutcome outcome = claim.accept(
                actor(handler), assessedAmount, comment, properties.secondApprovalThreshold(), clock.instant());
        log.info("Claim {} acceptance by handler {}: {}", claim.getReference(), handler.id(), outcome);
        return outcome;
    }

    public void approveAcceptance(long claimId, AuthenticatedUser approver, String comment) {
        Claim claim = accessService.loadForRead(claimId, approver);
        claim.approveAcceptance(actor(approver), comment, clock.instant());
        log.info("Claim {} acceptance approved by handler {}", claim.getReference(), approver.id());
    }

    public void reject(long claimId, AuthenticatedUser handler, String comment) {
        loadAssigned(claimId, handler).reject(actor(handler), comment, clock.instant());
    }

    public void markIndemnified(long claimId, AuthenticatedUser handler, String comment) {
        loadAssigned(claimId, handler).markIndemnified(actor(handler), comment, clock.instant());
    }

    public void close(long claimId, AuthenticatedUser handler, String comment) {
        loadAssigned(claimId, handler).close(actor(handler), comment, clock.instant());
    }

    public BigDecimal secondApprovalThreshold() {
        return properties.secondApprovalThreshold();
    }

    private Claim loadAssigned(long claimId, AuthenticatedUser handler) {
        Claim claim = accessService.loadForRead(claimId, handler);
        if (!claim.isAssignedTo(handler.id())) {
            throw new ForbiddenOperationException(
                    "NOT_ASSIGNED_HANDLER", "Seul le gestionnaire en charge du dossier peut effectuer cette action.");
        }
        return claim;
    }

    private AppUser actor(AuthenticatedUser user) {
        return userQueryService.getById(user.id());
    }
}
