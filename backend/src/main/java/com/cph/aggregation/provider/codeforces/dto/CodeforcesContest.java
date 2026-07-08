package com.cph.aggregation.provider.codeforces.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Representation of a single contest entry returned by the Codeforces API list endpoint.
 *
 * @param id                  the contest ID (e.g., 566)
 * @param name                the contest name (e.g., "Codeforces Round #317")
 * @param type                the type of contest (e.g., "CF", "IOI")
 * @param phase               the current lifecycle phase (e.g., "BEFORE", "CODING", "FINISHED")
 * @param frozen              true if the scoreboard is frozen, false otherwise
 * @param durationSeconds     duration of the contest in seconds
 * @param startTimeSeconds    scheduled start time as Unix epoch seconds
 * @param relativeTimeSeconds relative time to start/end in seconds
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CodeforcesContest(
        Integer id,
        String name,
        String type,
        String phase,
        Boolean frozen,
        Integer durationSeconds,
        Long startTimeSeconds,
        Integer relativeTimeSeconds
) {}
