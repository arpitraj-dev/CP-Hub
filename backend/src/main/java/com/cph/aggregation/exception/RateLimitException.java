package com.cph.aggregation.exception;

/**
 * Exception thrown when an external provider returns an HTTP 429 Rate Limit error.
 * Used to fast-fail syncs without pointless immediate retries.
 */
public class RateLimitException extends RuntimeException {
    public RateLimitException(String message) {
        super(message);
    }
}
