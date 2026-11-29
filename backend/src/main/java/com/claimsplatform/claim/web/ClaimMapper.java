package com.claimsplatform.claim.web;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.claim.domain.ClaimDocument;
import com.claimsplatform.claim.domain.ClaimStatusChange;
import com.claimsplatform.claim.service.ClaimDetails;
import com.claimsplatform.user.domain.AppUser;
import com.claimsplatform.user.web.UserReference;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface ClaimMapper {

    @Mapping(target = "contractNumber", source = "contract.contractNumber")
    @Mapping(target = "contractType", source = "contract.type")
    @Mapping(target = "insuredObject", source = "contract.insuredObject")
    @Mapping(target = "policyholder", source = "contract.holder")
    @Mapping(target = "awaitingSecondApproval", expression = "java(claim.isAwaitingSecondApproval())")
    ClaimSummaryResponse toSummary(Claim claim);

    @Mapping(target = "id", source = "claim.id")
    @Mapping(target = "reference", source = "claim.reference")
    @Mapping(target = "status", source = "claim.status")
    @Mapping(target = "type", source = "claim.type")
    @Mapping(target = "incidentDate", source = "claim.incidentDate")
    @Mapping(target = "description", source = "claim.description")
    @Mapping(target = "estimatedAmount", source = "claim.estimatedAmount")
    @Mapping(target = "declaredAt", source = "claim.declaredAt")
    @Mapping(target = "statusChangedAt", source = "claim.statusChangedAt")
    @Mapping(target = "documentsReminderSentAt", source = "claim.documentsReminderSentAt")
    @Mapping(target = "contract", source = "claim.contract")
    @Mapping(target = "policyholder", source = "claim.contract.holder")
    @Mapping(target = "assignedHandler", source = "claim.assignedHandler")
    @Mapping(target = "decision", expression = "java(toDecision(details))")
    ClaimDetailResponse toDetail(ClaimDetails details);

    StatusChangeResponse toResponse(ClaimStatusChange change);

    DocumentResponse toResponse(ClaimDocument document);

    /** Same rule as the detail: a policyholder does not see an acceptance that is still awaiting approval. */
    default ClaimSummaryResponse toSummary(Claim claim, boolean internalView) {
        ClaimSummaryResponse summary = toSummary(claim);
        if (internalView || !claim.isAwaitingSecondApproval()) {
            return summary;
        }
        return new ClaimSummaryResponse(
                summary.id(),
                summary.reference(),
                summary.status(),
                summary.type(),
                summary.contractNumber(),
                summary.contractType(),
                summary.insuredObject(),
                summary.policyholder(),
                summary.incidentDate(),
                summary.declaredAt(),
                summary.statusChangedAt(),
                summary.estimatedAmount(),
                null,
                false,
                summary.assignedHandler());
    }

    default ClaimDetailResponse.Decision toDecision(ClaimDetails details) {
        Claim claim = details.claim();
        if (!details.internalView() && claim.isAwaitingSecondApproval()) {
            return new ClaimDetailResponse.Decision(null, null, null, null, null);
        }
        if (!details.internalView()) {
            return new ClaimDetailResponse.Decision(
                    claim.getAssessedAmount(), claim.getIndemnityAmount(), null, null, null);
        }
        return new ClaimDetailResponse.Decision(
                claim.getAssessedAmount(),
                claim.getIndemnityAmount(),
                toReference(claim.getApprovalRequestedBy()),
                claim.getApprovalRequestedAt(),
                details.secondApprovalThreshold());
    }

    default UserReference toReference(AppUser user) {
        return user == null ? null : new UserReference(user.getId(), user.fullName());
    }
}
