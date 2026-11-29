package com.claimsplatform.followup.batch;

import com.claimsplatform.followup.service.DocumentsFollowUpService;
import java.time.Instant;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Closure runs before reminders so that a claim past both delays is closed rather than reminded first.
 *
 * <p>Readers take a snapshot of eligible ids when the step starts: paging over the very rows the step updates
 * would silently skip some of them as the result set shrinks.
 */
@Configuration
public class DocumentsFollowUpJobConfig {

    public static final String JOB_NAME = "documentsFollowUpJob";
    public static final String CLOSURE_STEP = "closeUnansweredClaims";
    public static final String REMINDER_STEP = "remindPolicyholders";
    public static final String REFERENCE_TIME = "referenceTime";
    public static final String TRIGGER = "trigger";
    public static final String TRIGGERED_BY = "triggeredBy";

    private static final int CHUNK_SIZE = 50;
    private static final String REFERENCE_TIME_PARAM = "#{jobParameters['" + REFERENCE_TIME + "']}";

    @Bean
    Job documentsFollowUpJob(
            JobRepository jobRepository, Step closeUnansweredClaimsStep, Step remindPolicyholdersStep) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .start(closeUnansweredClaimsStep)
                .next(remindPolicyholdersStep)
                .build();
    }

    @Bean
    Step closeUnansweredClaimsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ListItemReader<Long> claimsToCloseReader,
            ItemProcessor<Long, Long> closeIfStillUnanswered) {
        return new StepBuilder(CLOSURE_STEP, jobRepository)
                .<Long, Long>chunk(CHUNK_SIZE, transactionManager)
                .reader(claimsToCloseReader)
                .processor(closeIfStillUnanswered)
                .writer(new CountingItemWriter<>())
                .build();
    }

    @Bean
    Step remindPolicyholdersStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ListItemReader<Long> claimsToRemindReader,
            ItemProcessor<Long, Long> remindIfStillWaiting) {
        return new StepBuilder(REMINDER_STEP, jobRepository)
                .<Long, Long>chunk(CHUNK_SIZE, transactionManager)
                .reader(claimsToRemindReader)
                .processor(remindIfStillWaiting)
                .writer(new CountingItemWriter<>())
                .build();
    }

    @Bean
    @StepScope
    ListItemReader<Long> claimsToCloseReader(
            DocumentsFollowUpService service, @Value(REFERENCE_TIME_PARAM) String referenceTime) {
        return new ListItemReader<>(service.claimsToClose(Instant.parse(referenceTime)));
    }

    @Bean
    @StepScope
    ListItemReader<Long> claimsToRemindReader(
            DocumentsFollowUpService service, @Value(REFERENCE_TIME_PARAM) String referenceTime) {
        return new ListItemReader<>(service.claimsToRemind(Instant.parse(referenceTime)));
    }

    /** Acts on the claim inside the chunk transaction; a claim no longer eligible is filtered out of the counts. */
    @Bean
    @StepScope
    ItemProcessor<Long, Long> closeIfStillUnanswered(
            DocumentsFollowUpService service, @Value(REFERENCE_TIME_PARAM) String referenceTime) {
        Instant reference = Instant.parse(referenceTime);
        return id -> service.closeIfStillUnanswered(id, reference) ? id : null;
    }

    @Bean
    @StepScope
    ItemProcessor<Long, Long> remindIfStillWaiting(
            DocumentsFollowUpService service, @Value(REFERENCE_TIME_PARAM) String referenceTime) {
        Instant reference = Instant.parse(referenceTime);
        return id -> service.remindIfStillWaiting(id, reference) ? id : null;
    }

    /**
     * The work is done by the processors; writing only lets Spring Batch count the claims handled, which feeds the
     * execution report.
     */
    static final class CountingItemWriter<T> implements ItemWriter<T> {

        @Override
        public void write(Chunk<? extends T> chunk) {
            // Intentionally empty, see class comment.
        }
    }
}
