package com.cph.aggregation.provider.leetcode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Representation of a single contest entry returned by the LeetCode GraphQL API.
 *
 * @param title     the contest name (e.g., "Weekly Contest 371")
 * @param titleSlug the URL-safe identifier (e.g., "weekly-contest-371")
 * @param startTime scheduled start time as Unix epoch seconds
 * @param duration  contest duration in seconds
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LeetCodeContest(
        String title,
        String titleSlug,
        Long startTime,
        Integer duration
) {}
