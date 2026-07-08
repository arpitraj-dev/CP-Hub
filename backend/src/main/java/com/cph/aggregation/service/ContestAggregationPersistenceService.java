package com.cph.aggregation.service;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.dto.PersistResult;

import java.util.List;

/**
 * Persistence contract for the aggregation subsystem.
 *
 * <p>Encapsulates the upsert logic (insert-or-update) so the aggregation
 * orchestrator remains focused on provider coordination and does not
 * interact with the repository directly.
 */
public interface ContestAggregationPersistenceService {

    /**
     * Persists a batch of external contests using upsert semantics.
     *
     * <p><b>Lookup strategy:</b>
     * <ul>
     *   <li>If {@code providerContestId} is present → look up by
     *       {@code (platform, providerContestId)}.</li>
     *   <li>Otherwise → look up by {@code (platform, contestUrl)}.</li>
     * </ul>
     *
     * @param externalContests normalised contests to persist
     * @return counts of inserted vs. updated records
     */
    PersistResult persistContests(List<ExternalContest> externalContests);
}
