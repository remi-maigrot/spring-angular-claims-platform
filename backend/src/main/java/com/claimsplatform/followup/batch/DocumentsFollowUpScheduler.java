package com.claimsplatform.followup.batch;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * A single application instance is assumed. Several instances would need a distributed lock (ShedLock or
 * equivalent) to avoid running the job once per node.
 */
@Component
@EnableScheduling
@ConditionalOnProperty(prefix = "claims.follow-up", name = "scheduling-enabled", havingValue = "true")
class DocumentsFollowUpScheduler {

    private final DocumentsFollowUpLauncher launcher;

    DocumentsFollowUpScheduler(DocumentsFollowUpLauncher launcher) {
        this.launcher = launcher;
    }

    @Scheduled(cron = "${claims.follow-up.cron}", zone = "${claims.business-zone}")
    void runNightly() {
        launcher.run(FollowUpTrigger.SCHEDULED, "planificateur");
    }
}
