package com.claimsplatform.statistics;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.support.AbstractIntegrationTest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

class StatisticsIT extends AbstractIntegrationTest {

    @Test
    void reportsVolumesByStatusAndAverageTimeToDecision() throws Exception {
        var holder = fixtures.policyholder();
        var handler = fixtures.handler();
        var contract = fixtures.contract(holder, ContractType.AUTO);
        var accepted = fixtures.declaredClaim(contract);
        var rejected = fixtures.declaredClaim(contract);
        fixtures.declaredClaim(fixtures.contract(holder, ContractType.HOME));
        decide(accepted.getId(), handler.getId(), true);
        decide(rejected.getId(), handler.getId(), false);
        // Declared 4 and 2 days before their decision: 3 days on average.
        backdate(accepted.getId(), 4);
        backdate(rejected.getId(), 2);

        mockMvc.perform(get("/api/admin/statistics")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(fixtures.admin())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClaims").value(3))
                .andExpect(jsonPath("$.openClaims").value(2))
                .andExpect(jsonPath("$.byStatus.length()").value(7))
                .andExpect(
                        jsonPath("$.byStatus[?(@.status == 'DECLARED')].count").value(1))
                .andExpect(
                        jsonPath("$.byStatus[?(@.status == 'ACCEPTED')].count").value(1))
                .andExpect(jsonPath("$.byContractType[?(@.contractType == 'AUTO')].count")
                        .value(2))
                .andExpect(jsonPath("$.decidedClaims").value(2))
                .andExpect(jsonPath("$.averageProcessingDays").value(3.0))
                .andExpect(jsonPath("$.acceptanceRate").value(0.5));
    }

    @Test
    void invertedPeriodIsRejected() throws Exception {
        mockMvc.perform(get("/api/admin/statistics")
                        .param("from", "2026-06-01")
                        .param("to", "2026-01-01")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(fixtures.admin())))
                .andExpect(status().isBadRequest());
    }

    private void decide(long claimId, long handlerId, boolean accept) {
        String target = accept ? "ACCEPTED" : "REJECTED";
        var jdbc = fixtures.jdbc();
        jdbc.update(
                "insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at)"
                        + " values (?, 'UNDER_REVIEW', ?, ?, 'USER', now())",
                claimId,
                target,
                handlerId);
        jdbc.update(
                "update claim set status = ?, assigned_handler_id = ?, indemnity_amount = ? where id = ?",
                target,
                handlerId,
                accept ? new BigDecimal("1200.00") : null,
                claimId);
    }

    private void backdate(long claimId, int days) {
        fixtures.jdbc()
                .update(
                        "update claim set declared_at = ? where id = ?",
                        Timestamp.from(Instant.now().minusSeconds(days * 86_400L)),
                        claimId);
    }
}
