package com.claimsplatform.followup.service;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.repository.ClaimFollowUpRepository;
import com.claimsplatform.claim.repository.ClaimRepository;
import com.claimsplatform.followup.FollowUpProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business side of the nightly follow-up. Eligibility is evaluated against the run's reference time, then
 * re-checked on each claim right before acting, because a policyholder may answer while the job is running.
 */
@Service
public class DocumentsFollowUpService {

    static final String CLOSURE_COMMENT =
            "Clôture automatique : pièces demandées non reçues dans le délai de %d jours.";

    private final ClaimFollowUpRepository followUpRepository;
    private final ClaimRepository claimRepository;
    private final PolicyholderNotifier notifier;
    private final FollowUpProperties properties;
    private final Clock clock;

    public DocumentsFollowUpService(
            ClaimFollowUpRepository followUpRepository,
            ClaimRepository claimRepository,
            PolicyholderNotifier notifier,
            FollowUpProperties properties,
            Clock clock) {
        this.followUpRepository = followUpRepository;
        this.claimRepository = claimRepository;
        this.notifier = notifier;
        this.properties = properties;
        this.clock = clock;
    }

    public List<Long> claimsToClose(Instant referenceTime) {
        return followUpRepository.findWaitingForDocumentsSince(closureCutoff(referenceTime));
    }

    public List<Long> claimsToRemind(Instant referenceTime) {
        return followUpRepository.findDueForReminder(reminderCutoff(referenceTime));
    }

    /** Closes the claim if it is still eligible; returns false when the policyholder answered in the meantime. */
    @Transactional
    public boolean closeIfStillUnanswered(long claimId, Instant referenceTime) {
        Optional<Claim> claim = claimRepository
                .findWithContractById(claimId)
                .filter(c -> c.isWaitingForDocumentsSince(closureCutoff(referenceTime)));
        claim.ifPresent(c -> c.closeForMissingDocuments(
                CLOSURE_COMMENT.formatted(properties.closureDelay().toDays()), clock.instant()));
        return claim.isPresent();
    }

    @Transactional
    public boolean remindIfStillWaiting(long claimId, Instant referenceTime) {
        Optional<Claim> claim = claimRepository
                .findWithContractById(claimId)
                .filter(c -> c.isWaitingForDocumentsSince(reminderCutoff(referenceTime)))
                .filter(c -> c.getDocumentsReminderSentAt() == null);
        claim.ifPresent(c -> {
            c.markDocumentsReminderSent(clock.instant());
            notifier.documentsReminder(c);
        });
        return claim.isPresent();
    }

    private Instant closureCutoff(Instant referenceTime) {
        return referenceTime.minus(properties.closureDelay());
    }

    private Instant reminderCutoff(Instant referenceTime) {
        return referenceTime.minus(properties.reminderDelay());
    }
}
