package com.claimsplatform.claim.service;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.domain.ClaimAction;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.Role;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ClaimActionPolicy {

    public Set<ClaimAction> allowedActions(Claim claim, AuthenticatedUser user) {
        var actions = EnumSet.noneOf(ClaimAction.class);
        if (user.is(Role.POLICYHOLDER)
                && claim.isOwnedBy(user.id())
                && claim.getStatus().acceptsDocuments()) {
            actions.add(ClaimAction.UPLOAD_DOCUMENTS);
        }
        return actions;
    }
}
