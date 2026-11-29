package com.claimsplatform.statistics.repository;

import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.contract.domain.ContractType;
import com.claimsplatform.statistics.service.ClaimStatistics.ContractTypeCount;
import com.claimsplatform.statistics.service.ClaimStatistics.MonthCount;
import com.claimsplatform.statistics.service.ClaimStatistics.StatusCount;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Aggregations are done by PostgreSQL in plain SQL: they read many rows but return a handful. */
@Repository
public class ClaimStatisticsRepository {

    private static final String PERIOD = "c.declared_at >= :from and c.declared_at < :to";

    private final NamedParameterJdbcTemplate jdbc;

    public ClaimStatisticsRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<StatusCount> countByStatus(Instant from, Instant to) {
        return jdbc.query(
                "select c.status, count(*) as total from claim c where " + PERIOD + " group by c.status",
                period(from, to),
                (rs, i) -> new StatusCount(ClaimStatus.valueOf(rs.getString("status")), rs.getLong("total")));
    }

    public List<ContractTypeCount> countByContractType(Instant from, Instant to) {
        return jdbc.query(
                """
                select ct.type, count(*) as total
                from claim c join insurance_contract ct on ct.id = c.contract_id
                where %s group by ct.type order by ct.type
                """.formatted(PERIOD),
                period(from, to),
                (rs, i) -> new ContractTypeCount(ContractType.valueOf(rs.getString("type")), rs.getLong("total")));
    }

    public List<MonthCount> countByMonth(Instant from, Instant to, ZoneId zone) {
        return jdbc.query(
                """
                select to_char(c.declared_at at time zone :zone, 'YYYY-MM') as month, count(*) as total
                from claim c where %s group by month order by month
                """.formatted(PERIOD),
                period(from, to).addValue("zone", zone.getId()),
                (rs, i) -> new MonthCount(YearMonth.parse(rs.getString("month")), rs.getLong("total")));
    }

    public DecisionFigures decisionFigures(Instant from, Instant to) {
        return jdbc.queryForObject(
                """
                with first_decision as (
                    select h.claim_id, min(h.changed_at) as decided_at,
                           (array_agg(h.to_status order by h.changed_at))[1] as decision
                    from claim_status_change h
                    where h.to_status in ('ACCEPTED', 'REJECTED')
                    group by h.claim_id
                )
                select count(*) as decided,
                       avg(extract(epoch from (d.decided_at - c.declared_at)) / 86400) as average_days,
                       count(*) filter (where d.decision = 'ACCEPTED') as accepted
                from claim c join first_decision d on d.claim_id = c.id
                where %s
                """.formatted(PERIOD),
                period(from, to),
                (rs, i) -> new DecisionFigures(
                        rs.getLong("decided"), rs.getBigDecimal("average_days"), rs.getLong("accepted")));
    }

    public BigDecimal totalIndemnities(Instant from, Instant to) {
        return jdbc.queryForObject(
                "select coalesce(sum(c.indemnity_amount), 0) from claim c where " + PERIOD
                        + " and c.status in ('INDEMNIFIED', 'CLOSED')",
                period(from, to),
                BigDecimal.class);
    }

    private static MapSqlParameterSource period(Instant from, Instant to) {
        return new MapSqlParameterSource()
                .addValue("from", Timestamp.from(from))
                .addValue("to", Timestamp.from(to));
    }

    public record DecisionFigures(long decided, BigDecimal averageDays, long accepted) {}
}
