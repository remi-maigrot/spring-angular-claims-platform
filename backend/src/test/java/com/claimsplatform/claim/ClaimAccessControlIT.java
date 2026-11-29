package com.claimsplatform.claim;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.claimsplatform.claim.domain.Claim;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.support.AbstractIntegrationTest;
import com.claimsplatform.user.domain.AppUser;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

/** A policyholder must never reach another policyholder's claims, whatever the entry point. */
class ClaimAccessControlIT extends AbstractIntegrationTest {

    private static final byte[] PDF = "%PDF-1.4 constat amiable".getBytes();

    private AppUser owner;
    private AppUser intruder;
    private Claim ownersClaim;
    private long ownersDocumentId;

    @BeforeEach
    void setUp() throws Exception {
        owner = fixtures.policyholder();
        intruder = fixtures.policyholder();
        fixtures.contract(intruder, ContractType.AUTO);
        ownersClaim = fixtures.declaredClaim(fixtures.contract(owner, ContractType.AUTO));
        String body = mockMvc.perform(multipart("/api/claims/{id}/documents", ownersClaim.getId())
                        .file(new MockMultipartFile("files", "constat.pdf", "application/pdf", PDF))
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(owner)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        ownersDocumentId = Long.parseLong(body.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }

    @Test
    void ownerCanReadTheirClaimAndDownloadItsDocuments() throws Exception {
        mockMvc.perform(get("/api/claims/{id}", ownersClaim.getId())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documents.length()").value(1));
        mockMvc.perform(get("/api/claims/{id}/documents/{doc}/content", ownersClaim.getId(), ownersDocumentId)
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(content().bytes(PDF));
    }

    @Test
    void anotherPolicyholderGetsNotFoundOnTheClaim() throws Exception {
        mockMvc.perform(get("/api/claims/{id}", ownersClaim.getId())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(intruder)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Sinistre introuvable : " + ownersClaim.getId()));
    }

    @Test
    void anotherPolicyholderCannotDownloadItsDocuments() throws Exception {
        mockMvc.perform(get("/api/claims/{id}/documents/{doc}/content", ownersClaim.getId(), ownersDocumentId)
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(intruder)))
                .andExpect(status().isNotFound());
    }

    @Test
    void anotherPolicyholderCannotAttachDocumentsToIt() throws Exception {
        mockMvc.perform(multipart("/api/claims/{id}/documents", ownersClaim.getId())
                        .file(new MockMultipartFile("files", "facture.pdf", "application/pdf", PDF))
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(intruder)))
                .andExpect(status().isNotFound());
    }

    @Test
    void anotherPolicyholderDoesNotSeeItInTheList() throws Exception {
        mockMvc.perform(get("/api/claims")
                        .param("reference", ownersClaim.getReference())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(intruder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void listFiltersCannotBeUsedToWidenAPolicyholdersScope() throws Exception {
        mockMvc.perform(get("/api/claims")
                        .param("assignment", "ALL")
                        .param("holderId", String.valueOf(owner.getId()))
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(intruder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void anotherPolicyholderCannotDeclareOnTheOwnersContract() throws Exception {
        long ownersContractId = ownersClaim.getContract().getId();

        mockMvc.perform(post("/api/claims")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(intruder))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ClaimDeclarationIT.declaration(ownersContractId, "COLLISION", LocalDate.now())))
                .andExpect(status().isNotFound());
    }

    @Test
    void handlersCanReadAnyClaim() throws Exception {
        mockMvc.perform(get("/api/claims/{id}", ownersClaim.getId())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(fixtures.handler())))
                .andExpect(status().isOk());
    }

    @Test
    void administratorsHaveNoAccessToClaimFiles() throws Exception {
        mockMvc.perform(get("/api/claims/{id}", ownersClaim.getId())
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(fixtures.admin())))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCallersAreRejected() throws Exception {
        mockMvc.perform(get("/api/claims/{id}", ownersClaim.getId())).andExpect(status().isUnauthorized());
    }
}
