package com.cph.aggregation.dto;

/**
 * Tracks insert vs. update counts produced by the persistence layer
 * during a single batch of external contests.
 *
 * @param savedCount   number of newly inserted contests
 * @param updatedCount number of existing contests that were updated
 * @param skippedCount number of existing contests skipped because no fields changed
 */
public record PersistResult(
        int savedCount,
        int updatedCount,
        int skippedCount
) {

    /** Returns the total number of contests processed. */
    public int totalProcessed() {
        return savedCount + updatedCount + skippedCount;
    }
}
