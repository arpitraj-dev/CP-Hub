package com.cph.aggregation.provider.leetcode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents a single error entry in the GraphQL {@code errors} array.
 *
 * <p>GraphQL responses may return HTTP 200 with an {@code errors} field
 * containing one or more error objects. This record captures the error message.
 *
 * @param message the human-readable error description
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LeetCodeGraphQLError(
        String message
) {}
