package com.cph.aggregation;

import com.cph.aggregation.dto.AggregationResult;

/**
 * Orchestration contract for the contest aggregation subsystem.
 *
 * <p>Coordinates all registered {@link com.cph.aggregation.provider.ContestProvider}
 * instances, fetches contests in parallel, and delegates persistence to the
 * dedicated persistence service.
 *
 * <p>Designed for invocation by a future scheduler or an admin REST endpoint.
 */
public interface ContestAggregationService {

    /**
     * Runs a full aggregation cycle across all registered providers.
     *
     * <p>Each provider is invoked concurrently with a configurable timeout.
     * Provider-level failures are isolated: a single provider failing does
     * not prevent the remaining providers from completing successfully.
     *
     * @return an {@link AggregationResult} summarising the run
     */
    AggregationResult aggregateAll();
}
