package com.claimsplatform.followup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.claim.domain.TransitionOrigin;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.followup.batch.DocumentsFollowUpLauncher;
import com.claimsplatform.followup.batch.FollowUpTrigger;
import com.claimsplatform.support.AbstractIntegrationTest;
import com.claimsplatform.user.domain.AppUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

class DocumentsFollowUpJobIT extends AbstractIntegrationTest {

    @Autowired
    private DocumentsFollowUpLauncher launcher;

    private AppUser handler;
    private AppUser holder;

    @BeforeEach
    void setUp() {
        handler = fixtures.handler();
        holder = fixtures.policyholder();
    }

    @Test
    void closesClaimsUnansweredFor30DaysAndRemindsThoseWaitingFor15Days() {
        var contract = fixtures.contract(holder, ContractType.HOME);
        var recent = fixtures.claimWaitingForDocuments(contract, handler, 5);
        var dueForReminder = fixtures.claimWaitingForDocuments(contract, handler, 16);
        var dueForClosure = fixtures.claimWaitingForDocuments(contract, handler, 31);

        var report = launcher.run(FollowUpTrigger.MANUAL, "test");

        assertThat(report.status()).isEqualTo("COMPLETED");
        assertThat(report.closedClaims()).isEqualTo(1);
        assertThat(report.remindedClaims()).isEqualTo(1);

        var closed = fixtures.reload(dueForClosure.getId());
        assertThat(closed.getStatus()).isEqualTo(ClaimStatus.CLOSED);
        var lastChange = fixtures.jdbc()
                .queryForMap(
                        "select origin, changed_by_id, comment from claim_status_change where claim_id = ?"
                                + " order by changed_at desc, id desc limit 1",
                        dueForClosure.getId());
        assertThat(lastChange.get("origin")).isEqualTo(TransitionOrigin.SYSTEM.name());
        assertThat(lastChange.get("changed_by_id")).isNull();
        assertThat((String) lastChange.get("comment")).contains("30 jours");

        assertThat(fixtures.reload(dueForReminder.getId()).getDocumentsReminderSentAt())
                .isNotNull();
        assertThat(fixtures.reload(dueForReminder.getId()).getStatus()).isEqualTo(ClaimStatus.DOCUMENTS_REQUESTED);
        assertThat(fixtures.reload(recent.getId()).getDocumentsReminderSentAt()).isNull();
    }

    @Test
    void reminderIsSentOnlyOnce() {
        fixtures.claimWaitingForDocuments(fixtures.contract(holder, ContractType.AUTO), handler, 20);

        assertThat(launcher.run(FollowUpTrigger.MANUAL, "test").remindedClaims())
                .isEqualTo(1);
        assertThat(launcher.run(FollowUpTrigger.MANUAL, "test").remindedClaims())
                .isZero();
    }

    @Test
    void claimsInOtherStatusesAreLeftAlone() {
        var claim = fixtures.declaredClaim(fixtures.contract(holder, ContractType.AUTO));
        fixtures.backdateStatusChange(claim.getId(), 90);

        var report = launcher.run(FollowUpTrigger.MANUAL, "test");

        assertThat(report.closedClaims() + report.remindedClaims()).isZero();
        assertThat(fixtures.reload(claim.getId()).getStatus()).isEqualTo(ClaimStatus.DECLARED);
    }

    @Test
    void administratorTriggersTheJobAndReadsTheExecutionReports() throws Exception {
        fixtures.claimWaitingForDocuments(fixtures.contract(holder, ContractType.AUTO), handler, 40);
        var admin = fixtures.admin();

        mockMvc.perform(post("/api/admin/follow-up/executions")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(admin)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.trigger").value("MANUAL"))
                .andExpect(jsonPath("$.triggeredBy").value(admin.getEmail()))
                .andExpect(jsonPath("$.closedClaims").value(1))
                .andExpect(jsonPath("$.steps.length()").value(2));

        mockMvc.perform(get("/api/admin/follow-up/executions")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].triggeredBy").value(admin.getEmail()));
    }

    @Test
    void handlersCannotTriggerTheJob() throws Exception {
        mockMvc.perform(post("/api/admin/follow-up/executions")
                        .header(HttpHeaders.AUTHORIZATION, fixtures.bearer(fixtures.handler())))
                .andExpect(status().isForbidden());
    }
}
