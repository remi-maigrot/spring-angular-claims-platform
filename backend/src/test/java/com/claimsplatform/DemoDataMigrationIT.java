package com.claimsplatform;

import static org.assertj.core.api.Assertions.assertThat;

import com.claimsplatform.support.PostgresTestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration,classpath:db/demo")
@ActiveProfiles("test")
@Import(PostgresTestcontainersConfiguration.class)
class DemoDataMigrationIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void demoDataSetCoversEveryRole() {
        var roles = jdbcTemplate.queryForList("select distinct role from app_user", String.class);

        assertThat(roles).containsExactlyInAnyOrder("POLICYHOLDER", "CLAIMS_HANDLER", "ADMIN");
    }

    @Test
    void everyDemoContractBelongsToAPolicyholder() {
        Integer orphans = jdbcTemplate.queryForObject(
                "select count(*) from insurance_contract c join app_user u on u.id = c.holder_id"
                        + " where u.role <> 'POLICYHOLDER'",
                Integer.class);

        assertThat(orphans).isZero();
    }

    @Test
    void demoClaimsCoverEveryStatus() {
        var statuses = jdbcTemplate.queryForList("select distinct status from claim", String.class);

        assertThat(statuses)
                .containsExactlyInAnyOrder(
                        "DECLARED",
                        "UNDER_REVIEW",
                        "DOCUMENTS_REQUESTED",
                        "ACCEPTED",
                        "REJECTED",
                        "INDEMNIFIED",
                        "CLOSED");
    }

    @Test
    void lastHistoryEntryOfEveryDemoClaimMatchesItsCurrentStatus() {
        Integer inconsistent = jdbcTemplate.queryForObject("""
                select count(*) from claim c
                where c.status <> (select h.to_status from claim_status_change h
                                   where h.claim_id = c.id order by h.changed_at desc, h.id desc limit 1)
                   or c.status_changed_at <> (select max(h.changed_at) from claim_status_change h where h.claim_id = c.id)
                """, Integer.class);

        assertThat(inconsistent).isZero();
    }
}
