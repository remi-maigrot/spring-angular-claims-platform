package com.claimsplatform.claim;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.support.AbstractIntegrationTest;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class ClaimDeclarationIT extends AbstractIntegrationTest {

    @Test
    void policyholderDeclaresAClaimAndFindsItInTheirList() throws Exception {
        var holder = fixtures.policyholder();
        var contract = fixtures.contract(holder, ContractType.HOME);
        String token = fixtures.bearer(holder);

        mockMvc.perform(post("/api/claims")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(declaration(
                                contract.getId(),
                                "WATER_DAMAGE",
                                LocalDate.now().minusDays(1))))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, matchesPattern("/api/claims/\\d+")))
                .andExpect(jsonPath("$.reference").value(matchesPattern("SIN-\\d{4}-\\d{6}")))
                .andExpect(jsonPath("$.status").value("DECLARED"))
                .andExpect(jsonPath("$.history.length()").value(1))
                .andExpect(jsonPath("$.allowedActions[0]").value("UPLOAD_DOCUMENTS"));

        mockMvc.perform(get("/api/claims").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].contractNumber").value(contract.getContractNumber()));
    }

    @Test
    void terminatedContractIsRejectedWithABusinessRuleProblem() throws Exception {
        var holder = fixtures.policyholder();
        var contract = fixtures.contract(holder, ContractType.AUTO);
        contract.terminate(LocalDate.now().minusDays(5));
        fixtures.save(contract);

        mockMvc.perform(post("/api/claims")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(holder))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(declaration(
                                contract.getId(), "COLLISION", LocalDate.now().minusDays(10))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("CONTRACT_TERMINATED"));
    }

    @Test
    void invalidPayloadIsRejectedWithFieldViolations() throws Exception {
        var holder = fixtures.policyholder();

        mockMvc.perform(post("/api/claims")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(holder))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"COLLISION\", \"description\": \"trop court\", \"estimatedAmount\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[?(@.field == 'contractId')]").exists())
                .andExpect(jsonPath("$.violations[?(@.field == 'description')]").exists())
                .andExpect(jsonPath("$.violations[?(@.field == 'estimatedAmount')]")
                        .exists());
    }

    @Test
    void handlersCannotDeclareClaims() throws Exception {
        var contract = fixtures.contract(fixtures.policyholder(), ContractType.AUTO);

        mockMvc.perform(post("/api/claims")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(fixtures.handler()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(declaration(contract.getId(), "COLLISION", LocalDate.now())))
                .andExpect(status().isForbidden());
    }

    @Test
    void unsupportedSortPropertyIsRejected() throws Exception {
        mockMvc.perform(get("/api/claims")
                        .param("sort", "contract.holder.passwordHash")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(fixtures.handler())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void malformedRequestsGetAFrenchProblemDetail() throws Exception {
        String token = fixtures.bearer(fixtures.policyholder());

        mockMvc.perform(get("/api/claims/abc").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Valeur invalide pour le paramètre « claimId »."));
        mockMvc.perform(post("/api/claims")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"EARTHQUAKE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requête invalide"));
    }

    static String declaration(long contractId, String type, LocalDate incidentDate) {
        return """
                {
                  "contractId": %d,
                  "type": "%s",
                  "incidentDate": "%s",
                  "description": "Fuite du ballon d'eau chaude, plafond de la cuisine endommagé.",
                  "estimatedAmount": 2450.00
                }
                """.formatted(contractId, type, incidentDate);
    }
}
