package com.cph.exception;

/**
 * Thrown when an attempt is made to create a contest whose URL already exists.
 *
 * <p>Handled by {@code GlobalExceptionHandler} to produce an HTTP 409 (Conflict)
 * response, signalling to the client that the resource already exists.
 */
public class DuplicateContestException extends RuntimeException {

    private final String contestUrl;

    public DuplicateContestException(String contestUrl) {
        super("A contest with this URL already exists: " + contestUrl);
        this.contestUrl = contestUrl;
    }

    /** Returns the duplicate URL that triggered this exception. */
    public String getContestUrl() {
        return contestUrl;
    }
}
