package com.cph.aggregation.provider.leetcode.exception;

/**
 * Custom runtime exception representing an error during LeetCode API interaction.
 *
 * <p>Thrown for transient issues like connection timeouts, rate limiting,
 * GraphQL-level errors, or response parsing failures.
 */
public class LeetCodeApiException extends RuntimeException {

    /**
     * Constructs a new exception with a detail message.
     *
     * @param message the detail message
     */
    public LeetCodeApiException(String message) {
        super(message);
    }

    /**
     * Constructs a new exception with a detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause
     */
    public LeetCodeApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
