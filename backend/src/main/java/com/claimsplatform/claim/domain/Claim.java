package com.claimsplatform.claim.domain;

import com.claimsplatform.common.error.BusinessRuleException;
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
