package com.cph.aggregation.provider.hackerrank.exception;

/**
 * Custom runtime exception representing an error during HackerRank API interaction.
 */
public class HackerRankApiException extends RuntimeException {

    public HackerRankApiException(String message) {
        super(message);
    }

    public HackerRankApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
