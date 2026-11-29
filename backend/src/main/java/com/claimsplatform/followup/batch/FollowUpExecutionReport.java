package com.claimsplatform.followup.batch;

import java.time.Instant;
import java.util.List;

public record FollowUpExecutionReport(
        long executionId,
        String status,
        FollowUpTrigger trigger,
        String triggeredBy,
        Instant referenceTime,
        Instant startTime,
        Instant endTime,
        long closedClaims,
        long remindedClaims,
        List<StepReport> steps,
        String failureMessage) {

    public record StepReport(String name, String status, long readCount, long filterCount, long writeCount) {}
}
