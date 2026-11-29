package com.claimsplatform.claim.web;

import com.claimsplatform.claim.service.ClaimQueryService;
import com.claimsplatform.claim.service.ClaimWorkflowService;
import com.claimsplatform.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Every command answers with the updated claim so the client never has to guess the resulting state. */
@RestController
@RequestMapping("/api/claims/{claimId}")
@Tag(name = "Claim workflow")
public class ClaimWorkflowController {

    private final ClaimWorkflowService workflowService;
    private final ClaimQueryService queryService;
    private final ClaimMapper claimMapper;

    public ClaimWorkflowController(
            ClaimWorkflowService workflowService, ClaimQueryService queryService, ClaimMapper claimMapper) {
        this.workflowService = workflowService;
        this.queryService = queryService;
        this.claimMapper = claimMapper;
    }

    @PostMapping("/assignment")
    @PreAuthorize("hasRole('CLAIMS_HANDLER')")
    @Operation(summary = "Take charge of an unassigned claim, which moves it under review")
    public ClaimDetailResponse assignToMe(@PathVariable long claimId, AuthenticatedUser user) {
        workflowService.assignToMe(claimId, user);
        return detail(claimId, user);
    }

    @PostMapping("/documents-request")
    @PreAuthorize("hasRole('CLAIMS_HANDLER')")
    @Operation(summary = "Ask the policyholder for additional documents")
    public ClaimDetailResponse requestDocuments(
            @PathVariable long claimId, @Valid @RequestBody RequiredCommentRequest request, AuthenticatedUser user) {
        workflowService.requestDocuments(claimId, user, request.comment());
        return detail(claimId, user);
    }

    @PostMapping("/documents-submission")
    @PreAuthorize("hasRole('POLICYHOLDER')")
    @Operation(summary = "Send the requested documents back to the handler")
    public ClaimDetailResponse submitDocuments(
            @PathVariable long claimId, @Valid @RequestBody CommentRequest request, AuthenticatedUser user) {
        workflowService.submitRequestedDocuments(claimId, user, request.comment());
        return detail(claimId, user);
    }

    @PostMapping("/acceptance")
    @PreAuthorize("hasRole('CLAIMS_HANDLER')")
    @Operation(summary = "Accept the claim; above the threshold the acceptance waits for a second handler")
    public ClaimDetailResponse accept(
            @PathVariable long claimId, @Valid @RequestBody AcceptClaimRequest request, AuthenticatedUser user) {
        workflowService.accept(claimId, user, request.assessedAmount(), request.comment());
        return detail(claimId, user);
    }

    @PostMapping("/acceptance/approval")
    @PreAuthorize("hasRole('CLAIMS_HANDLER')")
    @Operation(summary = "Approve an acceptance proposed by another handler")
    public ClaimDetailResponse approveAcceptance(
            @PathVariable long claimId, @Valid @RequestBody CommentRequest request, AuthenticatedUser user) {
        workflowService.approveAcceptance(claimId, user, request.comment());
        return detail(claimId, user);
    }

    @PostMapping("/rejection")
    @PreAuthorize("hasRole('CLAIMS_HANDLER')")
    @Operation(summary = "Reject the claim")
    public ClaimDetailResponse reject(
            @PathVariable long claimId, @Valid @RequestBody RequiredCommentRequest request, AuthenticatedUser user) {
        workflowService.reject(claimId, user, request.comment());
        return detail(claimId, user);
    }

    @PostMapping("/indemnification")
    @PreAuthorize("hasRole('CLAIMS_HANDLER')")
    @Operation(summary = "Record that the indemnity has been paid")
    public ClaimDetailResponse markIndemnified(
            @PathVariable long claimId, @Valid @RequestBody CommentRequest request, AuthenticatedUser user) {
        workflowService.markIndemnified(claimId, user, request.comment());
        return detail(claimId, user);
    }

    @PostMapping("/closure")
    @PreAuthorize("hasRole('CLAIMS_HANDLER')")
    @Operation(summary = "Close a rejected or indemnified claim")
    public ClaimDetailResponse close(
            @PathVariable long claimId, @Valid @RequestBody CommentRequest request, AuthenticatedUser user) {
        workflowService.close(claimId, user, request.comment());
        return detail(claimId, user);
    }

    private ClaimDetailResponse detail(long claimId, AuthenticatedUser user) {
        return claimMapper.toDetail(queryService.get(claimId, user));
    }
}
