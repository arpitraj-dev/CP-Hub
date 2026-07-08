package com.cph.aggregation.provider.codeforces.exception;

/**
 * Custom runtime exception representing an error during Codeforces API interaction.
 *
 * <p>Thrown for transient issues like connection timeouts, bad API responses,
 * or parsing failures.
 */
public class CodeforcesApiException extends RuntimeException {

    /**
     * Constructs a new exception with a detail message.
     *
     * @param message the detail message
     */
    public CodeforcesApiException(String message) {
        super(message);
    }

    /**
     * Constructs a new exception with a detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause
     */
    public CodeforcesApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
