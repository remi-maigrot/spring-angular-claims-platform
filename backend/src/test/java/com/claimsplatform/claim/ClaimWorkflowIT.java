package com.claimsplatform.claim;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.support.AbstractIntegrationTest;
import com.claimsplatform.user.domain.AppUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

/** Contract ceiling 20 000 €, deductible 300 €, second approval above 10 000 € (application.yml). */
class ClaimWorkflowIT extends AbstractIntegrationTest {

    private AppUser holder;
    private AppUser julien;
    private AppUser sophie;
    private Claim claim;

    @BeforeEach
    void setUp() {
        holder = fixtures.policyholder();
        julien = fixtures.handler();
        sophie = fixtures.handler();
        claim = fixtures.declaredClaim(fixtures.contract(holder, ContractType.AUTO));
    }

    @Test
    void handlerTakesAClaimThroughToClosureAndEveryStepIsTraced() throws Exception {
        command(julien, "assignment", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$.assignedHandler.id").value(julien.getId()))
                .andExpect(jsonPath("$.allowedActions").value(hasItems("ACCEPT", "REJECT")));
        command(julien, "acceptance", "{\"assessedAmount\": 2300.00, \"comment\": \"Devis du garage conforme.\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.decision.assessedAmount").value(2300.00))
                .andExpect(jsonPath("$.decision.indemnityAmount").value(2000.00));
        command(julien, "indemnification", "{\"comment\": \"Virement émis.\"}").andExpect(status().isOk());
        command(julien, "closure", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.history.length()").value(5))
                .andExpect(jsonPath("$.history[2].fromStatus").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$.history[2].toStatus").value("ACCEPTED"))
                .andExpect(jsonPath("$.history[2].changedBy.id").value(julien.getId()))
                .andExpect(jsonPath("$.history[2].comment").value("Devis du garage conforme."))
                .andExpect(jsonPath("$.history[2].changedAt").exists());
    }

    @Test
    void forbiddenTransitionIsRejectedWithConflict() throws Exception {
        command(julien, "assignment", null);

        command(julien, "indemnification", "{}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATUS_TRANSITION"));
        command(julien, "closure", "{}").andExpect(status().isConflict());

        mockMvc.perform(get("/api/claims/{id}", claim.getId())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(julien)))
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$.history.length()").value(2));
    }

    @Test
    void onlyTheAssignedHandlerCanDecide() throws Exception {
        command(julien, "assignment", null);

        command(sophie, "rejection", "{\"comment\": \"Hors garantie.\"}")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_ASSIGNED_HANDLER"));
        command(sophie, "assignment", null).andExpect(status().isConflict());
    }

    @Test
    void rejectionRequiresAComment() throws Exception {
        command(julien, "assignment", null);

        command(julien, "rejection", "{\"comment\": \"  \"}").andExpect(status().isBadRequest());
    }

    @Test
    void largeIndemnityNeedsTheApprovalOfAnotherHandler() throws Exception {
        command(julien, "assignment", null);

        command(julien, "acceptance", "{\"assessedAmount\": 15300.00}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$.decision.indemnityAmount").value(15000.00))
                .andExpect(jsonPath("$.decision.approvalRequestedBy.id").value(julien.getId()));
        mockMvc.perform(get("/api/claims/{id}", claim.getId())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(holder)))
                .andExpect(jsonPath("$.decision.indemnityAmount").doesNotExist())
                .andExpect(jsonPath("$.decision.approvalRequestedBy").doesNotExist());
        mockMvc.perform(get("/api/claims").header(HttpHeaders.AUTHORIZATION, fixtures.bearer(holder)))
                .andExpect(jsonPath("$.content[0].indemnityAmount").doesNotExist())
                .andExpect(jsonPath("$.content[0].awaitingSecondApproval").value(false));
        mockMvc.perform(get("/api/claims").header(HttpHeaders.AUTHORIZATION, fixtures.bearer(sophie)))
                .andExpect(jsonPath("$.content[0].indemnityAmount").value(15000.00))
                .andExpect(jsonPath("$.content[0].awaitingSecondApproval").value(true));
        command(julien, "acceptance/approval", "{}")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SAME_HANDLER_APPROVAL"));

        command(sophie, "acceptance/approval", "{\"comment\": \"Expertise contrôlée.\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.decision.approvalRequestedBy").doesNotExist())
                .andExpect(jsonPath("$.history[2].changedBy.id").value(sophie.getId()));
    }

    @Test
    void ceilingCapsTheIndemnity() throws Exception {
        command(julien, "assignment", null);

        command(julien, "acceptance", "{\"assessedAmount\": 60000.00}")
                .andExpect(jsonPath("$.decision.indemnityAmount").value(20000.00));
    }

    @Test
    void policyholderAnswersADocumentRequest() throws Exception {
        command(julien, "assignment", null);
        command(julien, "documents-request", "{\"comment\": \"Merci de joindre le constat amiable.\"}")
                .andExpect(jsonPath("$.status").value("DOCUMENTS_REQUESTED"));

        command(holder, "documents-submission", "{}")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("NO_NEW_DOCUMENT"));
        mockMvc.perform(multipart("/api/claims/{id}/documents", claim.getId())
                        .file(new MockMultipartFile("files", "constat.pdf", "application/pdf", "%PDF-1.6".getBytes()))
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(holder)))
                .andExpect(status().isCreated());
        command(holder, "documents-submission", "{\"comment\": \"Constat ajouté.\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
    }

    @Test
    void policyholdersCannotUseHandlerCommands() throws Exception {
        command(holder, "assignment", null).andExpect(status().isForbidden());
        command(holder, "acceptance", "{\"assessedAmount\": 100}").andExpect(status().isForbidden());
    }

    @Test
    void anotherPolicyholderCannotAnswerTheRequest() throws Exception {
        command(julien, "assignment", null);
        command(julien, "documents-request", "{\"comment\": \"Merci de joindre le constat.\"}");

        command(fixtures.policyholder(), "documents-submission", "{}").andExpect(status().isNotFound());
    }

    private ResultActions command(AppUser user, String path, String body) throws Exception {
        var request = post("/api/claims/{id}/" + path, claim.getId())
                .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(user));
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        return mockMvc.perform(request);
    }
}
