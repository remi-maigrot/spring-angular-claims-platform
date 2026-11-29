package com.claimsplatform.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.claimsplatform.claim.service.DocumentContentPolicy;
import com.claimsplatform.common.error.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class DocumentContentPolicyTest {

    private final DocumentContentPolicy policy = new DocumentContentPolicy();

    @Test
    void detectsTypeFromContentRatherThanFromTheDeclaredContentType() {
        var pdf = new MockMultipartFile("files", "constat.pdf", "application/octet-stream", "%PDF-1.7 ...".getBytes());

        assertThat(policy.detectContentType(pdf)).isEqualTo("application/pdf");
    }

    @Test
    void rejectsAnExecutableDisguisedAsAPdf() {
        var disguised = new MockMultipartFile("files", "facture.pdf", "application/pdf", new byte[] {0x4D, 0x5A, 0, 0});

        assertThatThrownBy(() -> policy.detectContentType(disguised))
                .isInstanceOfSatisfying(
                        BusinessRuleException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo("UNSUPPORTED_DOCUMENT_TYPE"));
    }

    @Test
    void rejectsEmptyFiles() {
        var empty = new MockMultipartFile("files", "photo.jpg", "image/jpeg", new byte[0]);

        assertThatThrownBy(() -> policy.detectContentType(empty)).isInstanceOf(BusinessRuleException.class);
    }
}
