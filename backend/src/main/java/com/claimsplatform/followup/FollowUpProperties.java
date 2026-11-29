package com.claimsplatform.followup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Nightly follow-up of claims waiting for documents: a reminder after {@code reminderDelay}, automatic closure
 * after {@code closureDelay}, both counted from the documents request.
 */
@Validated
@ConfigurationProperties(prefix = "claims.follow-up")
public record FollowUpProperties(
        @NotNull Duration reminderDelay,
        @NotNull Duration closureDelay,
        @NotBlank String cron,
        boolean schedulingEnabled) {

    public FollowUpProperties {
        if (reminderDelay != null && closureDelay != null && reminderDelay.compareTo(closureDelay) >= 0) {
            throw new IllegalArgumentException("claims.follow-up.reminder-delay must be shorter than closure-delay");
        }
    }
}
