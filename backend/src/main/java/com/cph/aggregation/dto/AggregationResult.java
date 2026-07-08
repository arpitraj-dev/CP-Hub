package com.cph.aggregation.dto;

import com.cph.enums.Platform;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Comprehensive report produced by the aggregation orchestrator after
 * coordinating all registered contest providers.
 *
 * <p>Designed for consumption by future scheduler jobs, monitoring
 * dashboards, and structured log output.
 *
 * @param executionTime       wall-clock duration of the entire aggregation run
 * @param totalFetched        total contests fetched across all successful providers
 * @param totalSaved          number of newly inserted contests
 * @param totalUpdated        number of existing contests that were updated
 * @param totalSkipped        number of existing contests skipped because no fields changed
 * @param successfulPlatforms platforms that returned contests without error
 * @param failedPlatforms     map of platform → error message for providers that failed
 */
public record AggregationResult(
        Duration executionTime,
        int totalFetched,
        int totalSaved,
        int totalUpdated,
        int totalSkipped,
        List<Platform> successfulPlatforms,
        Map<Platform, String> failedPlatforms
) {

    /** Returns {@code true} if every registered provider completed successfully. */
    public boolean isFullySuccessful() {
        return failedPlatforms.isEmpty();
    }

    /** Returns the total number of registered providers that were invoked. */
    public int totalProviders() {
        return successfulPlatforms.size() + failedPlatforms.size();
    }
}
