package com.cph.exception;

/**
 * Thrown when a contest lookup by ID yields no result.
 *
 * <p>Handled by {@code GlobalExceptionHandler} to produce an HTTP 404
 * response with a human-readable message.
 */
public class ContestNotFoundException extends RuntimeException {

    private final Long contestId;

    public ContestNotFoundException(Long contestId) {
        super("Contest not found with id: " + contestId);
        this.contestId = contestId;
    }

    /** Returns the ID that was looked up. */
    public Long getContestId() {
        return contestId;
    }
}
