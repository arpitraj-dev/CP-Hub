package com.cph.aggregation.provider.hackerearth.exception;

/**
 * Custom runtime exception representing an error during HackerEarth API interaction.
 */
public class HackerEarthApiException extends RuntimeException {

    public HackerEarthApiException(String message) {
        super(message);
    }

    public HackerEarthApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
