package com.cph.aggregation.scheduler;

import com.cph.aggregation.ContestAggregationService;
import com.cph.aggregation.dto.AggregationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Periodically triggers the {@link ContestAggregationService}.
 * 
 * <p>Ensures that executions do not overlap and that the scheduler thread
 * never terminates due to uncaught exceptions from the aggregation logic.
 */
@Component
public class ContestSyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(ContestSyncScheduler.class);

    private final ContestAggregationService aggregationService;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    public ContestSyncScheduler(ContestAggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    /**
     * Executes the automatic synchronization cycle based on the configured intervals.
     */
    @Scheduled(
            fixedDelayString = "${app.sync.fixed-delay-ms:3600000}",
            initialDelayString = "${app.sync.initial-delay-ms:30000}"
    )
    public void syncContests() {
        if (!isRunning.compareAndSet(false, true)) {
            log.warn("Synchronization cycle skipped: Previous cycle is still running.");
            return;
        }

        String syncId = UUID.randomUUID().toString();
        log.info("[Sync ID: {}] Starting automatic contest synchronization...", syncId);

        try {
            AggregationResult result = aggregationService.aggregateAll();
            
            log.info("[Sync ID: {}] Synchronization completed successfully in {}ms. " +
                            "Providers processed: {}, successful: {}, failed: {}. " +
                            "Contests fetched: {}, inserted: {}, updated: {}, skipped: {}.",
                    syncId,
                    result.executionTime().toMillis(),
                    result.totalProviders(),
                    result.successfulPlatforms().size(),
                    result.failedPlatforms().size(),
                    result.totalFetched(),
                    result.totalSaved(),
                    result.totalUpdated(),
                    result.totalSkipped()
            );
            
            if (!result.failedPlatforms().isEmpty()) {
                log.warn("[Sync ID: {}] The following platforms failed during sync: {}", 
                        syncId, result.failedPlatforms());
            }

        } catch (Exception e) {
            log.error("[Sync ID: {}] Critical error during automatic synchronization: {}", 
                    syncId, e.getMessage(), e);
        } finally {
            isRunning.set(false);
            log.debug("[Sync ID: {}] Synchronization lock released.", syncId);
        }
    }
}
