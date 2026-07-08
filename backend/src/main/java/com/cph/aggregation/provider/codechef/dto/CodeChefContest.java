package com.cph.aggregation.provider.codechef.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representation of a single contest entry returned by the CodeChef API.
 *
 * <p>Uses {@link JsonProperty} to map the snake_case JSON field names
 * to Java-standard camelCase fields.
 *
 * @param contestCode        the unique contest identifier (e.g., "START246")
 * @param contestName        the contest display name (e.g., "Starters 246")
 * @param contestStartDateIso the start time as ISO 8601 with offset (e.g., "2026-07-08T20:00:00+05:30")
 * @param contestEndDateIso   the end time as ISO 8601 with offset
 * @param contestDuration    the duration in minutes as a string (e.g., "120")
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CodeChefContest(
        @JsonProperty("contest_code") String contestCode,
        @JsonProperty("contest_name") String contestName,
        @JsonProperty("contest_start_date_iso") String contestStartDateIso,
        @JsonProperty("contest_end_date_iso") String contestEndDateIso,
        @JsonProperty("contest_duration") String contestDuration
) {}
