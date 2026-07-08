package com.cph.aggregation.provider.leetcode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Root wrapper for the LeetCode GraphQL API response.
 *
 * <p>A valid GraphQL response may contain a {@code data} field, an {@code errors}
 * field, or both. The client must check both fields to detect GraphQL-level failures
 * even when the HTTP status is 200 OK.
 *
 * @param data   the response data block (nullable if only errors are present)
 * @param errors the list of GraphQL errors (nullable if the request succeeded)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LeetCodeResponse(
        LeetCodeData data,
        List<LeetCodeGraphQLError> errors
) {}
