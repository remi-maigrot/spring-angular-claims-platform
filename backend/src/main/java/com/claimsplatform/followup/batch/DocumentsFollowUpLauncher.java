package com.claimsplatform.followup.batch;

import com.claimsplatform.common.error.ConflictException;
import com.claimsplatform.followup.batch.FollowUpExecutionReport.StepReport;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.stereotype.Service;

@Service
public class DocumentsFollowUpLauncher {

    private static final Logger log = LoggerFactory.getLogger(DocumentsFollowUpLauncher.class);

    private final JobLauncher jobLauncher;
    private final JobExplorer jobExplorer;
    private final Job documentsFollowUpJob;
    private final Clock clock;

    public DocumentsFollowUpLauncher(
            JobLauncher jobLauncher, JobExplorer jobExplorer, Job documentsFollowUpJob, Clock clock) {
        this.jobLauncher = jobLauncher;
        this.jobExplorer = jobExplorer;
        this.documentsFollowUpJob = documentsFollowUpJob;
        this.clock = clock;
    }

    /** Runs synchronously: the job only touches claims waiting for documents, a small set by nature. */
    public FollowUpExecutionReport run(FollowUpTrigger trigger, String triggeredBy) {
        if (!jobExplorer
                .findRunningJobExecutions(DocumentsFollowUpJobConfig.JOB_NAME)
                .isEmpty()) {
            throw new ConflictException("FOLLOW_UP_ALREADY_RUNNING", "Le traitement de relance est déjà en cours.");
        }
        var parameters = new JobParametersBuilder()
                .addString(
                        DocumentsFollowUpJobConfig.REFERENCE_TIME,
                        clock.instant().toString())
                .addString(DocumentsFollowUpJobConfig.TRIGGER, trigger.name(), false)
                .addString(DocumentsFollowUpJobConfig.TRIGGERED_BY, triggeredBy, false)
                .toJobParameters();
        try {
            JobExecution execution = jobLauncher.run(documentsFollowUpJob, parameters);
            var report = toReport(execution);
            log.info(
                    "Documents follow-up {} ({}): {} closed, {} reminded",
                    report.executionId(),
                    report.status(),
                    report.closedClaims(),
                    report.remindedClaims());
            return report;
        } catch (JobExecutionAlreadyRunningException ex) {
            throw new ConflictException("FOLLOW_UP_ALREADY_RUNNING", "Le traitement de relance est déjà en cours.");
        } catch (Exception ex) {
            throw new IllegalStateException("Documents follow-up could not be started", ex);
        }
    }

    public List<FollowUpExecutionReport> recentExecutions(int limit) {
        return jobExplorer.getJobInstances(DocumentsFollowUpJobConfig.JOB_NAME, 0, limit).stream()
                .flatMap(instance -> jobExplorer.getJobExecutions(instance).stream())
                .sorted(Comparator.comparing(JobExecution::getId).reversed())
                .limit(limit)
                .map(this::toReport)
                .toList();
    }

    private FollowUpExecutionReport toReport(JobExecution execution) {
        var parameters = execution.getJobParameters();
        var steps = execution.getStepExecutions().stream()
                .sorted(Comparator.comparing(StepExecution::getId))
                .map(step -> new StepReport(
                        step.getStepName(),
                        step.getStatus().name(),
                        step.getReadCount(),
                        step.getFilterCount(),
                        step.getWriteCount()))
                .toList();
        String failure = execution.getAllFailureExceptions().stream()
                .map(Throwable::getMessage)
                .collect(Collectors.joining(" | "));
        return new FollowUpExecutionReport(
                execution.getId(),
                execution.getStatus().name(),
                FollowUpTrigger.valueOf(parameters.getString(DocumentsFollowUpJobConfig.TRIGGER)),
                parameters.getString(DocumentsFollowUpJobConfig.TRIGGERED_BY),
                Instant.parse(parameters.getString(DocumentsFollowUpJobConfig.REFERENCE_TIME)),
                toInstant(execution.getStartTime()),
                toInstant(execution.getEndTime()),
                writeCount(steps, DocumentsFollowUpJobConfig.CLOSURE_STEP),
                writeCount(steps, DocumentsFollowUpJobConfig.REMINDER_STEP),
                steps,
                failure.isEmpty() ? null : failure);
    }

    private static long writeCount(List<StepReport> steps, String stepName) {
        return steps.stream()
                .filter(step -> step.name().equals(stepName))
                .mapToLong(StepReport::writeCount)
                .sum();
    }

    // Spring Batch stores local date-times in the JVM default zone.
    private static Instant toInstant(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.atZone(ZoneId.systemDefault()).toInstant();
    }
}
