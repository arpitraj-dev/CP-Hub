package com.cph.aggregation.provider.leetcode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Represents the {@code data} block in the LeetCode GraphQL response.
 *
 * @param topTwoContests the list of upcoming/active contest entries
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LeetCodeData(
        List<LeetCodeContest> topTwoContests
) {}
