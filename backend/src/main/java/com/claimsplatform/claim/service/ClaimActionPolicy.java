package com.claimsplatform.claim.service;

import static com.claimsplatform.claim.domain.TransitionOrigin.USER;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.domain.ClaimAction;
import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.Role;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Commands offered to the client. It mirrors the checks done by the workflow service and the aggregate, which
 * remain the authority: hiding a button is not access control.
 */
@Component
public class ClaimActionPolicy {

    public Set<ClaimAction> allowedActions(Claim claim, AuthenticatedUser user) {
        var actions = EnumSet.noneOf(ClaimAction.class);
        ClaimStatus status = claim.getStatus();
        if (user.is(Role.POLICYHOLDER) && claim.isOwnedBy(user.id())) {
            if (status.acceptsDocuments()) {
                actions.add(ClaimAction.UPLOAD_DOCUMENTS);
            }
            if (status == ClaimStatus.DOCUMENTS_REQUESTED) {
                actions.add(ClaimAction.SUBMIT_DOCUMENTS);
            }
        }
        if (user.is(Role.CLAIMS_HANDLER)) {
            addHandlerActions(claim, user, actions);
        }
        return actions;
    }

    private static void addHandlerActions(Claim claim, AuthenticatedUser user, Set<ClaimAction> actions) {
        ClaimStatus status = claim.getStatus();
        if (claim.getAssignedHandler() == null && status.canTransitionTo(ClaimStatus.UNDER_REVIEW, USER)) {
            actions.add(ClaimAction.ASSIGN);
        }
        if (claim.isAwaitingSecondApproval()
                && !claim.getApprovalRequestedBy().getId().equals(user.id())) {
            actions.add(ClaimAction.APPROVE_ACCEPTANCE);
        }
        if (!claim.isAssignedTo(user.id())) {
            return;
        }
        if (status.canTransitionTo(ClaimStatus.DOCUMENTS_REQUESTED, USER)) {
            actions.add(ClaimAction.REQUEST_DOCUMENTS);
        }
        if (status.canTransitionTo(ClaimStatus.ACCEPTED, USER)) {
            actions.add(ClaimAction.ACCEPT);
        }
        if (status.canTransitionTo(ClaimStatus.REJECTED, USER)) {
            actions.add(ClaimAction.REJECT);
        }
        if (status.canTransitionTo(ClaimStatus.INDEMNIFIED, USER)) {
            actions.add(ClaimAction.MARK_INDEMNIFIED);
        }
        if (status.canTransitionTo(ClaimStatus.CLOSED, USER)) {
            actions.add(ClaimAction.CLOSE);
        }
    }
}
