package com.cph.aggregation.impl;

import com.cph.aggregation.ContestAggregationService;
import com.cph.aggregation.dto.AggregationResult;
import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.dto.PersistResult;
import com.cph.aggregation.provider.ContestProvider;
import com.cph.aggregation.service.ContestAggregationPersistenceService;
import com.cph.config.AggregationProperties;
import com.cph.enums.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Production implementation of {@link ContestAggregationService}.
 *
 * <p>Runs all registered {@link ContestProvider} beans in parallel using
 * Java 21 virtual threads, applies a configurable per-provider timeout,
 * and delegates database writes to the persistence service.
 *
 * <p><b>Partial failure resilience:</b> each provider is executed
 * independently. If a provider throws or times out, its error is captured
 * in the {@link AggregationResult} and the remaining providers continue
 * unaffected.
 */
@Service
public class ContestAggregationServiceImpl implements ContestAggregationService {

    private static final Logger log = LoggerFactory.getLogger(ContestAggregationServiceImpl.class);

    private final List<ContestProvider> providers;
    private final ContestAggregationPersistenceService persistenceService;
    private final AggregationProperties properties;

    public ContestAggregationServiceImpl(
            List<ContestProvider> providers,
            ContestAggregationPersistenceService persistenceService,
            AggregationProperties properties) {
        this.providers = providers;
        this.persistenceService = persistenceService;
        this.properties = properties;
    }

    @Override
    public AggregationResult aggregateAll() {
        log.info("Starting aggregation cycle with {} registered provider(s)", providers.size());
        Instant start = Instant.now();

        Map<Platform, String> failedPlatforms = new LinkedHashMap<>();
        Map<Platform, List<ExternalContest>> fetchedByPlatform =
                fetchFromAllProviders(failedPlatforms);

        int totalFetched = 0;
        int totalSaved = 0;
        int totalUpdated = 0;
        int totalSkipped = 0;
        List<Platform> successfulPlatforms = new ArrayList<>();

        for (var entry : fetchedByPlatform.entrySet()) {
            Platform platform = entry.getKey();
            List<ExternalContest> contests = entry.getValue();
            totalFetched += contests.size();
            successfulPlatforms.add(platform);

            PersistResult result = persistenceService.persistContests(contests);
            totalSaved += result.savedCount();
            totalUpdated += result.updatedCount();
            totalSkipped += result.skippedCount();

            log.info("Platform {} — fetched={}, saved={}, updated={}, skipped={}",
                    platform, contests.size(), result.savedCount(), result.updatedCount(), result.skippedCount());
        }

        Duration executionTime = Duration.between(start, Instant.now());

        AggregationResult result = new AggregationResult(
                executionTime, totalFetched, totalSaved, totalUpdated, totalSkipped,
                List.copyOf(successfulPlatforms), Map.copyOf(failedPlatforms));

        log.info("Aggregation complete in {}ms — fetched={}, saved={}, updated={}, skipped={}, failed={}",
                executionTime.toMillis(), totalFetched, totalSaved, totalUpdated, totalSkipped,
                failedPlatforms.size());

        return result;
    }

    /**
     * Invokes all providers concurrently and collects their results.
     * Failed providers are recorded in the supplied {@code failedPlatforms} map.
     */
    private Map<Platform, List<ExternalContest>> fetchFromAllProviders(
            Map<Platform, String> failedPlatforms) {

        if (providers.isEmpty()) {
            log.warn("No contest providers registered — skipping fetch");
            return Map.of();
        }

        Map<Platform, List<ExternalContest>> results = new LinkedHashMap<>();
        long timeoutSeconds = properties.getProviderTimeoutSeconds();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Map<Platform, CompletableFuture<List<ExternalContest>>> futures =
                    new LinkedHashMap<>();

            for (ContestProvider provider : providers) {
                CompletableFuture<List<ExternalContest>> future =
                        CompletableFuture.supplyAsync(provider::fetchContests, executor)
                                .orTimeout(timeoutSeconds, TimeUnit.SECONDS);
                futures.put(provider.getPlatform(), future);
            }

            for (var entry : futures.entrySet()) {
                collectProviderResult(
                        entry.getKey(), entry.getValue(), results, failedPlatforms);
            }
        }

        return results;
    }

    /**
     * Joins a single provider future, recording success or failure.
     */
    private void collectProviderResult(
            Platform platform,
            CompletableFuture<List<ExternalContest>> future,
            Map<Platform, List<ExternalContest>> results,
            Map<Platform, String> failedPlatforms) {
        try {
            List<ExternalContest> contests = future.join();
            results.put(platform, contests);
            log.info("Provider {} returned {} contest(s)", platform, contests.size());
        } catch (Exception ex) {
            String message = extractRootCauseMessage(ex);
            failedPlatforms.put(platform, message);
            log.error("Provider {} failed: {}", platform, message);
        }
    }

    /**
     * Extracts a meaningful message from potentially nested exceptions.
     */
    private String extractRootCauseMessage(Exception ex) {
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        return cause.getClass().getSimpleName() + ": " + cause.getMessage();
    }
}
