package com.claimsplatform.claim.domain;

import com.claimsplatform.common.error.BusinessRuleException;
import com.claimsplatform.common.error.ConflictException;
import com.claimsplatform.common.error.ForbiddenOperationException;
import com.claimsplatform.contract.domain.InsuranceContract;
import com.claimsplatform.user.domain.AppUser;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "claim")
public class Claim {

    public static final int MAX_DOCUMENTS = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id", updatable = false)
    private InsuranceContract contract;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    @Column(name = "incident_date", nullable = false)
    private LocalDate incidentDate;

    @Column(nullable = false)
    private String description;

    @Column(name = "estimated_amount", nullable = false)
    private BigDecimal estimatedAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_handler_id")
    private AppUser assignedHandler;

    @Column(name = "assessed_amount")
    private BigDecimal assessedAmount;

    @Column(name = "indemnity_amount")
    private BigDecimal indemnityAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approval_requested_by_id")
    private AppUser approvalRequestedBy;

    @Column(name = "approval_requested_at")
    private Instant approvalRequestedAt;

    @Column(name = "declared_at", nullable = false, updatable = false)
    private Instant declaredAt;

    @Column(name = "status_changed_at", nullable = false)
    private Instant statusChangedAt;

    @Column(name = "documents_reminder_sent_at")
    private Instant documentsReminderSentAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "claim", cascade = CascadeType.PERSIST)
    @OrderBy("changedAt asc, id asc")
    private List<ClaimStatusChange> statusHistory = new ArrayList<>();

    @OneToMany(mappedBy = "claim", cascade = CascadeType.PERSIST)
    @OrderBy("uploadedAt asc, id asc")
    private List<ClaimDocument> documents = new ArrayList<>();

    protected Claim() {}

    private Claim(
            String reference,
            InsuranceContract contract,
            ClaimType type,
            LocalDate incidentDate,
            String description,
            BigDecimal estimatedAmount,
            Instant declaredAt) {
        this.reference = reference;
        this.contract = contract;
        this.type = type;
        this.incidentDate = incidentDate;
        this.description = description;
        this.estimatedAmount = estimatedAmount;
        this.declaredAt = declaredAt;
    }

    /** Coverage rules are checked by the caller, which knows the business date. */
    public static Claim declare(
            String reference,
            InsuranceContract contract,
            ClaimType type,
            LocalDate incidentDate,
            String description,
            BigDecimal estimatedAmount,
            AppUser declaredBy,
            Instant now) {
        var claim = new Claim(reference, contract, type, incidentDate, description, estimatedAmount, now);
        claim.status = ClaimStatus.DECLARED;
        claim.statusChangedAt = now;
        claim.statusHistory.add(
                new ClaimStatusChange(claim, null, ClaimStatus.DECLARED, declaredBy, TransitionOrigin.USER, now, null));
        return claim;
    }

    public ClaimDocument attachDocument(
            String fileName, String contentType, long sizeBytes, String storageKey, AppUser uploadedBy, Instant now) {
        if (!status.acceptsDocuments()) {
            throw new BusinessRuleException(
                    "DOCUMENTS_LOCKED", "Le dossier n'accepte plus de pièces jointes dans son statut actuel.");
        }
        if (documents.size() >= MAX_DOCUMENTS) {
            throw new BusinessRuleException(
                    "TOO_MANY_DOCUMENTS",
                    "Un dossier ne peut pas contenir plus de %d pièces.".formatted(MAX_DOCUMENTS));
        }
        var document = new ClaimDocument(this, fileName, contentType, sizeBytes, storageKey, uploadedBy, now);
        documents.add(document);
        return document;
    }

    public boolean isOwnedBy(long userId) {
        return contract.isHeldBy(userId);
    }

    public boolean isAssignedTo(long userId) {
        return assignedHandler != null && assignedHandler.getId() == userId;
    }

    public boolean isAwaitingSecondApproval() {
        return approvalRequestedBy != null;
    }

    public void assignTo(AppUser handler, Instant now) {
        if (assignedHandler != null) {
            throw new ConflictException(
                    "ALREADY_ASSIGNED", "Ce dossier est déjà attribué à " + assignedHandler.fullName() + ".");
        }
        transitionTo(ClaimStatus.UNDER_REVIEW, handler, TransitionOrigin.USER, null, now);
        assignedHandler = handler;
    }

    public void requestDocuments(AppUser handler, String comment, Instant now) {
        transitionTo(ClaimStatus.DOCUMENTS_REQUESTED, handler, TransitionOrigin.USER, comment, now);
        clearPendingDecision();
        documentsReminderSentAt = null;
    }

    /** The policyholder answers a request: at least one document must have been added since the request. */
    public void submitRequestedDocuments(AppUser policyholder, String comment, Instant now) {
        if (status == ClaimStatus.DOCUMENTS_REQUESTED
                && documents.stream().noneMatch(d -> d.getUploadedAt().isAfter(statusChangedAt))) {
            throw new BusinessRuleException(
                    "NO_NEW_DOCUMENT", "Ajoutez au moins une pièce avant de transmettre votre réponse.");
        }
        transitionTo(ClaimStatus.UNDER_REVIEW, policyholder, TransitionOrigin.USER, comment, now);
    }

    /**
     * Accepts the claim, or parks the decision until a second handler approves it when the indemnity exceeds
     * the threshold. The claim stays under review meanwhile, so the regular life cycle is unchanged.
     */
    public AcceptanceOutcome accept(
            AppUser handler, BigDecimal assessed, String comment, BigDecimal approvalThreshold, Instant now) {
        if (!status.canTransitionTo(ClaimStatus.ACCEPTED, TransitionOrigin.USER)) {
            throw new InvalidClaimTransitionException(status, ClaimStatus.ACCEPTED);
        }
        BigDecimal indemnity = IndemnityCalculator.indemnity(assessed, contract);
        assessedAmount = assessed;
        indemnityAmount = indemnity;
        if (indemnity.compareTo(approvalThreshold) > 0) {
            approvalRequestedBy = handler;
            approvalRequestedAt = now;
            return AcceptanceOutcome.PENDING_SECOND_APPROVAL;
        }
        clearApprovalRequest();
        transitionTo(ClaimStatus.ACCEPTED, handler, TransitionOrigin.USER, comment, now);
        return AcceptanceOutcome.ACCEPTED;
    }

    public void approveAcceptance(AppUser approver, String comment, Instant now) {
        if (!isAwaitingSecondApproval()) {
            throw new ConflictException("NO_PENDING_APPROVAL", "Aucune acceptation n'est en attente de validation.");
        }
        if (approvalRequestedBy.getId().equals(approver.getId())) {
            throw new ForbiddenOperationException(
                    "SAME_HANDLER_APPROVAL",
                    "La validation doit être faite par un autre gestionnaire que l'auteur de la proposition.");
        }
        String trace = "Acceptation validée en second regard, proposée par " + approvalRequestedBy.fullName() + ".";
        transitionTo(ClaimStatus.ACCEPTED, approver, TransitionOrigin.USER, join(trace, comment), now);
        clearApprovalRequest();
    }

    public void reject(AppUser handler, String comment, Instant now) {
        transitionTo(ClaimStatus.REJECTED, handler, TransitionOrigin.USER, comment, now);
        clearPendingDecision();
    }

    public void markIndemnified(AppUser handler, String comment, Instant now) {
        transitionTo(ClaimStatus.INDEMNIFIED, handler, TransitionOrigin.USER, comment, now);
    }

    public void close(AppUser handler, String comment, Instant now) {
        transitionTo(ClaimStatus.CLOSED, handler, TransitionOrigin.USER, comment, now);
    }

    public boolean isWaitingForDocumentsSince(Instant cutoff) {
        return status == ClaimStatus.DOCUMENTS_REQUESTED && !statusChangedAt.isAfter(cutoff);
    }

    public void markDocumentsReminderSent(Instant now) {
        if (status != ClaimStatus.DOCUMENTS_REQUESTED) {
            throw new InvalidClaimTransitionException(status, status);
        }
        documentsReminderSentAt = now;
    }

    public void closeForMissingDocuments(String comment, Instant now) {
        transitionTo(ClaimStatus.CLOSED, null, TransitionOrigin.SYSTEM, comment, now);
    }

    private void clearPendingDecision() {
        if (isAwaitingSecondApproval()) {
            assessedAmount = null;
            indemnityAmount = null;
            clearApprovalRequest();
        }
    }

    private void clearApprovalRequest() {
        approvalRequestedBy = null;
        approvalRequestedAt = null;
    }

    private static String join(String trace, String comment) {
        return comment == null || comment.isBlank() ? trace : trace + " " + comment;
    }

    void transitionTo(ClaimStatus target, AppUser actor, TransitionOrigin origin, String comment, Instant now) {
        if (!status.canTransitionTo(target, origin)) {
            throw new InvalidClaimTransitionException(status, target);
        }
        statusHistory.add(new ClaimStatusChange(this, status, target, actor, origin, now, comment));
        status = target;
        statusChangedAt = now;
    }

    public Long getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public InsuranceContract getContract() {
        return contract;
    }

    public ClaimType getType() {
        return type;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getEstimatedAmount() {
        return estimatedAmount;
    }

    public AppUser getAssignedHandler() {
        return assignedHandler;
    }

    public BigDecimal getAssessedAmount() {
        return assessedAmount;
    }

    public BigDecimal getIndemnityAmount() {
        return indemnityAmount;
    }

    public AppUser getApprovalRequestedBy() {
        return approvalRequestedBy;
    }

    public Instant getApprovalRequestedAt() {
        return approvalRequestedAt;
    }

    public Instant getDeclaredAt() {
        return declaredAt;
    }

    public Instant getStatusChangedAt() {
        return statusChangedAt;
    }

    public Instant getDocumentsReminderSentAt() {
        return documentsReminderSentAt;
    }

    public long getVersion() {
        return version;
    }

    public List<ClaimStatusChange> getStatusHistory() {
        return Collections.unmodifiableList(statusHistory);
    }

    public List<ClaimDocument> getDocuments() {
        return Collections.unmodifiableList(documents);
    }
}
