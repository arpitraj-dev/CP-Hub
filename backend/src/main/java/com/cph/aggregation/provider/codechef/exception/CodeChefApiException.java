package com.cph.aggregation.provider.codechef.exception;

/**
 * Custom runtime exception representing an error during CodeChef API interaction.
 *
 * <p>Thrown for transient issues like connection timeouts, rate limiting,
 * non-success API status, or response parsing failures.
 */
public class CodeChefApiException extends RuntimeException {

    /**
     * Constructs a new exception with a detail message.
     *
     * @param message the detail message
     */
    public CodeChefApiException(String message) {
        super(message);
    }

    /**
     * Constructs a new exception with a detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause
     */
    public CodeChefApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
