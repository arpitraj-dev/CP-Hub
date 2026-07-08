package com.cph.aggregation.provider.leetcode.dto;

/**
 * Represents the JSON body sent as an HTTP POST to the LeetCode GraphQL API.
 *
 * <p>The GraphQL query string and operation name are encapsulated here
 * to prevent platform-specific logic from leaking into shared infrastructure.
 *
 * @param query         the GraphQL query string
 * @param operationName the GraphQL operation name
 */
public record LeetCodeRequest(
        String query,
        String operationName
) {

    private static final String TOP_TWO_CONTESTS_QUERY =
            "query topTwoContests { topTwoContests { title titleSlug startTime duration } }";

    /**
     * Creates the default request for fetching upcoming contests.
     *
     * @return a pre-configured request targeting the topTwoContests query
     */
    public static LeetCodeRequest defaultQuery() {
        return new LeetCodeRequest(TOP_TWO_CONTESTS_QUERY, "topTwoContests");
    }
}
