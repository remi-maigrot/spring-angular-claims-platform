package com.claimsplatform.claim;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;

class ClaimDocumentIT extends AbstractIntegrationTest {

    @Test
    void storesSeveralDocumentsAndKeepsOnlyTheBaseFileName() throws Exception {
        var holder = fixtures.policyholder();
        var claim = fixtures.declaredClaim(fixtures.contract(holder, ContractType.HOME));

        mockMvc.perform(multipart("/api/claims/{id}/documents", claim.getId())
                        .file(new MockMultipartFile(
                                "files", "../../etc/devis.pdf", "application/pdf", "%PDF-1.5".getBytes()))
                        .file(new MockMultipartFile(
                                "files", "photo.png", "image/png", new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D}))
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(holder)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fileName").value("devis.pdf"))
                .andExpect(jsonPath("$[1].contentType").value("image/png"));
    }

    @Test
    void rejectsUnsupportedFilesWithoutStoringAnything() throws Exception {
        var holder = fixtures.policyholder();
        var claim = fixtures.declaredClaim(fixtures.contract(holder, ContractType.HOME));

        mockMvc.perform(multipart("/api/claims/{id}/documents", claim.getId())
                        .file(new MockMultipartFile("files", "devis.pdf", "application/pdf", "%PDF-1.5".getBytes()))
                        .file(new MockMultipartFile("files", "script.pdf", "application/pdf", "#!/bin/sh".getBytes()))
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(holder)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_DOCUMENT_TYPE"));
    }
}
