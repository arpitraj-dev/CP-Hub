package com.cph.enums;

/**
 * Lifecycle status of a contest.
 *
 * <p>In Phase 1, this is set manually during data seeding.
 * A future background scheduler (Spring Scheduler) will automatically
 * transition statuses based on {@code startTime} and {@code endTime}.
 *
 * <p>Transition model:
 * <pre>
 *   UPCOMING → LIVE (when current time >= startTime)
 *   LIVE     → FINISHED (when current time >= endTime)
 * </pre>
 */
public enum ContestStatus {

    UPCOMING,
    LIVE,
    FINISHED
}
