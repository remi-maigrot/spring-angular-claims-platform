package com.claimsplatform.claim.service;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.repository.ClaimRepository;
import com.claimsplatform.common.error.ResourceNotFoundException;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.Role;
import org.springframework.stereotype.Service;

/**
 * Single entry point for loading a claim on behalf of a user. A policyholder asking for someone else's
 * claim gets the same 404 as for a claim that does not exist, so references cannot be probed.
 */
@Service
public class ClaimAccessService {

    private final ClaimRepository claimRepository;

    public ClaimAccessService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    public Claim loadForRead(long claimId, AuthenticatedUser user) {
        Claim claim = claimRepository.findWithContractById(claimId).orElseThrow(() -> notFound(claimId));
        boolean visible = switch (user.role()) {
            case POLICYHOLDER -> claim.isOwnedBy(user.id());
            case CLAIMS_HANDLER -> true;
            case ADMIN -> false;
        };
        if (!visible) {
            throw notFound(claimId);
        }
        return claim;
    }

    public Claim loadOwnedBy(long claimId, AuthenticatedUser user) {
        Claim claim = loadForRead(claimId, user);
        if (!user.is(Role.POLICYHOLDER)) {
            throw notFound(claimId);
        }
        return claim;
    }

    private static ResourceNotFoundException notFound(long claimId) {
        return ResourceNotFoundException.of("Sinistre", claimId);
    }
}
