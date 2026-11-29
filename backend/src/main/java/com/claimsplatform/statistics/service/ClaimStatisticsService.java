package com.claimsplatform.statistics.service;

import com.claimsplatform.claim.domain.ClaimStatus;
import com.claimsplatform.common.error.BadRequestException;
import com.claimsplatform.statistics.repository.ClaimStatisticsRepository;
import com.claimsplatform.statistics.service.ClaimStatistics.StatusCount;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ClaimStatisticsService {

    // A claim is still open while a decision or a payment is pending; rejected and paid files only await archiving.
    private static final Set<ClaimStatus> SETTLED_STATUSES =
            EnumSet.of(ClaimStatus.REJECTED, ClaimStatus.INDEMNIFIED, ClaimStatus.CLOSED);

    private final ClaimStatisticsRepository repository;
    private final Clock clock;

    public ClaimStatisticsService(ClaimStatisticsRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Period bounds are inclusive business dates; by default the last twelve months. */
    public ClaimStatistics compute(LocalDate from, LocalDate to) {
        LocalDate end = to != null ? to : LocalDate.now(clock);
        LocalDate start = from != null ? from : end.minusMonths(12).plusDays(1);
        if (start.isAfter(end)) {
            throw new BadRequestException("La date de début doit précéder la date de fin.");
        }
        Instant fromInstant = start.atStartOfDay(clock.getZone()).toInstant();
        Instant toInstant = end.plusDays(1).atStartOfDay(clock.getZone()).toInstant();

        List<StatusCount> byStatus = completeStatuses(repository.countByStatus(fromInstant, toInstant));
        long total = byStatus.stream().mapToLong(StatusCount::count).sum();
        long open = byStatus.stream()
                .filter(count -> !SETTLED_STATUSES.contains(count.status()))
                .mapToLong(StatusCount::count)
                .sum();
        var decisions = repository.decisionFigures(fromInstant, toInstant);

        return new ClaimStatistics(
                start,
                end,
                total,
                open,
                byStatus,
                repository.countByContractType(fromInstant, toInstant),
                repository.countByMonth(fromInstant, toInstant, clock.getZone()),
                decisions.decided(),
                decisions.averageDays() == null ? null : decisions.averageDays().setScale(1, RoundingMode.HALF_UP),
                decisions.decided() == 0
                        ? null
                        : BigDecimal.valueOf(decisions.accepted())
                                .divide(BigDecimal.valueOf(decisions.decided()), 3, RoundingMode.HALF_UP),
                repository.totalIndemnities(fromInstant, toInstant));
    }

    // Statuses without any claim are reported with a zero count so that charts keep a stable shape.
    private static List<StatusCount> completeStatuses(List<StatusCount> counts) {
        Map<ClaimStatus, StatusCount> byStatus =
                counts.stream().collect(Collectors.toMap(StatusCount::status, Function.identity()));
        return Arrays.stream(ClaimStatus.values())
                .map(status -> byStatus.getOrDefault(status, new StatusCount(status, 0)))
                .toList();
    }
}
