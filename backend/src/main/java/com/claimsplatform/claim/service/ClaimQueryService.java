package com.claimsplatform.claim.service;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.repository.ClaimDocumentRepository;
import com.claimsplatform.claim.repository.ClaimRepository;
import com.claimsplatform.claim.repository.ClaimSearchCriteria;
import com.claimsplatform.claim.repository.ClaimSpecifications;
import com.claimsplatform.claim.repository.ClaimStatusChangeRepository;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.Role;
import java.time.Clock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ClaimQueryService {

    private final ClaimRepository claimRepository;
    private final ClaimStatusChangeRepository statusChangeRepository;
    private final ClaimDocumentRepository documentRepository;
    private final ClaimAccessService accessService;
    private final ClaimActionPolicy actionPolicy;
    private final ClaimWorkflowProperties workflowProperties;
    private final Clock clock;

    public ClaimQueryService(
            ClaimRepository claimRepository,
            ClaimStatusChangeRepository statusChangeRepository,
            ClaimDocumentRepository documentRepository,
            ClaimAccessService accessService,
            ClaimActionPolicy actionPolicy,
            ClaimWorkflowProperties workflowProperties,
            Clock clock) {
        this.claimRepository = claimRepository;
        this.statusChangeRepository = statusChangeRepository;
        this.documentRepository = documentRepository;
        this.accessService = accessService;
        this.actionPolicy = actionPolicy;
        this.workflowProperties = workflowProperties;
        this.clock = clock;
    }

    public Page<Claim> search(AuthenticatedUser user, ClaimSearchCriteria criteria, Pageable pageable) {
        ClaimSearchCriteria scoped = user.is(Role.POLICYHOLDER) ? restrictToHolder(criteria, user.id()) : criteria;
        return claimRepository.findAll(ClaimSpecifications.matching(scoped, clock.getZone()), pageable);
    }

    public ClaimDetails get(long claimId, AuthenticatedUser user) {
        Claim claim = accessService.loadForRead(claimId, user);
        return new ClaimDetails(
                claim,
                statusChangeRepository.findByClaimIdOrderByChangedAtAscIdAsc(claimId),
                documentRepository.findByClaimIdOrderByUploadedAtAscIdAsc(claimId),
                actionPolicy.allowedActions(claim, user),
                workflowProperties.secondApprovalThreshold(),
                user.is(Role.CLAIMS_HANDLER));
    }

    private static ClaimSearchCriteria restrictToHolder(ClaimSearchCriteria criteria, long holderId) {
        return new ClaimSearchCriteria(
                holderId,
                criteria.statuses(),
                criteria.type(),
                criteria.contractType(),
                criteria.reference(),
                null,
                false,
                criteria.declaredFrom(),
                criteria.declaredTo());
    }
}
