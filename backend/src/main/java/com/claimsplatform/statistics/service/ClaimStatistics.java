package com.claimsplatform.statistics.service;

import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.contract.domain.ContractType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Processing time is measured from the declaration to the first decision (acceptance or rejection): it is the
 * part of the life cycle the claims department controls, payment and closure depending on other teams.
 */
public record ClaimStatistics(
        LocalDate from,
        LocalDate to,
        long totalClaims,
        long openClaims,
        List<StatusCount> byStatus,
        List<ContractTypeCount> byContractType,
        List<MonthCount> declarationsByMonth,
        long decidedClaims,
        BigDecimal averageProcessingDays,
        BigDecimal acceptanceRate,
        BigDecimal totalIndemnities) {

    public record StatusCount(ClaimStatus status, long count) {}

    public record ContractTypeCount(ContractType contractType, long count) {}

    public record MonthCount(YearMonth month, long count) {}
}
