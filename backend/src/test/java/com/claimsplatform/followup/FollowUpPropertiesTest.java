package com.claimsplatform.followup;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class FollowUpPropertiesTest {

    @Test
    void reminderMustComeBeforeClosure() {
        assertThatIllegalArgumentException()
                .isThrownBy(
                        () -> new FollowUpProperties(Duration.ofDays(30), Duration.ofDays(15), "0 0 2 * * *", true));
    }
}
