package com.claimsplatform.claim.web;

import com.claimsplatform.claim.repository.ClaimSearchCriteria;
import com.claimsplatform.claim.service.ClaimDeclarationService;
import com.claimsplatform.claim.service.ClaimDocumentService;
import com.claimsplatform.claim.service.ClaimQueryService;
import com.claimsplatform.claim.service.DeclareClaimCommand;
import com.claimsplatform.claim.web.ClaimSearchParams.Assignment;
import com.claimsplatform.common.web.PageResponse;
import com.claimsplatform.common.web.SortWhitelist;
import com.claimsplatform.security.AuthenticatedUser;
import com.claimsplatform.user.domain.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/claims")
@PreAuthorize("hasAnyRole('POLICYHOLDER', 'CLAIMS_HANDLER')")
@Tag(name = "Claims")
public class ClaimController {

    private static final Set<String> SORTABLE =
            Set.of("declaredAt", "incidentDate", "estimatedAmount", "reference", "status", "statusChangedAt");

    private final ClaimDeclarationService declarationService;
    private final ClaimQueryService queryService;
    private final ClaimDocumentService documentService;
    private final ClaimMapper claimMapper;

    public ClaimController(
            ClaimDeclarationService declarationService,
            ClaimQueryService queryService,
            ClaimDocumentService documentService,
            ClaimMapper claimMapper) {
        this.declarationService = declarationService;
        this.queryService = queryService;
        this.documentService = documentService;
        this.claimMapper = claimMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('POLICYHOLDER')")
    @Operation(summary = "Declare a claim on one of the policyholder's contracts")
    public ResponseEntity<ClaimDetailResponse> declare(
            @Valid @RequestBody DeclareClaimRequest request, AuthenticatedUser user) {
        var claim = declarationService.declare(
                user,
                new DeclareClaimCommand(
                        request.contractId(),
                        request.type(),
                        request.incidentDate(),
                        request.description(),
                        request.estimatedAmount()));
        var body = claimMapper.toDetail(queryService.get(claim.getId(), user));
        return ResponseEntity.created(URI.create("/api/claims/" + claim.getId()))
                .body(body);
    }

    @GetMapping
    @Operation(summary = "Search claims: policyholders only ever see their own")
    public PageResponse<ClaimSummaryResponse> search(
            @ParameterObject ClaimSearchParams params,
            @ParameterObject @PageableDefault(size = 20, sort = "declaredAt", direction = Sort.Direction.DESC)
                    Pageable pageable,
            AuthenticatedUser user) {
        var page = queryService.search(user, toCriteria(params, user), SortWhitelist.check(pageable, SORTABLE));
        boolean internalView = user.is(Role.CLAIMS_HANDLER);
        return PageResponse.of(page, claim -> claimMapper.toSummary(claim, internalView));
    }

    @GetMapping("/{claimId}")
    @Operation(summary = "Claim with its status history and documents")
    public ClaimDetailResponse get(@PathVariable long claimId, AuthenticatedUser user) {
        return claimMapper.toDetail(queryService.get(claimId, user));
    }

    @PostMapping(path = "/{claimId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('POLICYHOLDER')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Attach supporting documents (PDF, JPEG, PNG, 10 MB max each)")
    public List<DocumentResponse> uploadDocuments(
            @PathVariable long claimId, @RequestPart("files") List<MultipartFile> files, AuthenticatedUser user) {
        return documentService.upload(claimId, user, files).stream()
                .map(claimMapper::toResponse)
                .toList();
    }

    @GetMapping("/{claimId}/documents/{documentId}/content")
    @Operation(summary = "Download a document")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable long claimId, @PathVariable long documentId, AuthenticatedUser user) {
        var content = documentService.download(claimId, documentId, user);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(content.contentType()))
                .contentLength(content.sizeBytes())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(content.fileName(), StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(content.resource());
    }

    private static ClaimSearchCriteria toCriteria(ClaimSearchParams params, AuthenticatedUser user) {
        Assignment assignment = params.assignment() == null ? Assignment.ALL : params.assignment();
        return new ClaimSearchCriteria(
                null,
                params.status(),
                params.type(),
                params.contractType(),
                params.reference(),
                assignment == Assignment.MINE ? user.id() : null,
                assignment == Assignment.UNASSIGNED,
                params.declaredFrom(),
                params.declaredTo());
    }
}
