package com.cph.aggregation.provider.codeforces.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Wrapper for the Codeforces API contest list response.
 *
 * @param status  the API response status (typically "OK" or "FAILED")
 * @param comment detail comment if the API call failed
 * @param result  the list of contest details returned
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CodeforcesResponse(
        String status,
        String comment,
        List<CodeforcesContest> result
) {}
