package com.cph.aggregation.provider.codechef.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Root wrapper for the CodeChef contest list API response.
 *
 * <p>The API returns categorized contest lists. We consume only
 * {@code present_contests} (live) and {@code future_contests} (upcoming).
 *
 * @param status          the API response status (typically "success")
 * @param presentContests the list of currently running contests
 * @param futureContests  the list of upcoming contests
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CodeChefResponse(
        String status,
        @JsonProperty("present_contests") List<CodeChefContest> presentContests,
        @JsonProperty("future_contests") List<CodeChefContest> futureContests
) {}
