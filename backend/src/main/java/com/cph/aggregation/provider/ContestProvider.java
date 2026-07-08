package com.cph.aggregation.provider;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.enums.Platform;

import java.util.List;

/**
 * Abstraction for an external contest data source.
 *
 * <p>Each competitive programming platform (Codeforces, LeetCode, etc.)
 * implements this interface to fetch and normalise its contest data into
 * the common {@link ExternalContest} representation.
 *
 * <p><b>Adding a new provider:</b>
 * <ol>
 *   <li>Create a class implementing {@code ContestProvider}.</li>
 *   <li>Annotate it with {@code @Component}.</li>
 *   <li>Spring will automatically register it with the aggregation service.</li>
 * </ol>
 *
 * <p>Implementations should throw unchecked exceptions on transient failures
 * (network errors, parsing errors). The aggregation orchestrator catches these
 * per-provider and records them without affecting other providers.
 */
public interface ContestProvider {

    /**
     * Fetches contests from the external platform and returns them in
     * normalised form.
     *
     * @return list of normalised contests; never {@code null}
     */
    List<ExternalContest> fetchContests();

    /**
     * Identifies the platform this provider handles.
     *
     * @return the platform enum constant
     */
    Platform getPlatform();
}
