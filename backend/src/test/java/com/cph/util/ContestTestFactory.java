package com.cph.util;

import com.cph.dto.request.ContestFilterRequest;
import com.cph.dto.request.ContestRequest;
import com.cph.entity.Contest;
import com.cph.enums.ContestStatus;
import com.cph.enums.Platform;

import java.time.LocalDateTime;

/**
 * Shared test fixtures for contest-related unit and integration tests.
 *
 * <p>Centralises object construction so that adding a new field to
 * {@link Contest} or {@link ContestRequest} only requires a change here.
 */
public final class ContestTestFactory {

    private static final LocalDateTime BASE_TIME =
            LocalDateTime.of(2026, 8, 1, 10, 0);

    private ContestTestFactory() {}

    /** Returns a fully populated {@link ContestRequest}. */
    public static ContestRequest validRequest() {
        ContestRequest req = new ContestRequest();
        req.setTitle("Codeforces Round #999");
        req.setPlatform(Platform.CODEFORCES);
        req.setContestUrl("https://codeforces.com/contest/999");
        req.setStartTime(BASE_TIME);
        req.setEndTime(BASE_TIME.plusHours(2));
        req.setDurationMinutes(120);
        req.setStatus(ContestStatus.UPCOMING);
        return req;
    }

    /** Returns a detached {@link Contest} entity with a preset ID. */
    public static Contest sampleEntity(Long id) {
        Contest contest = Contest.builder()
                .title("Codeforces Round #999")
                .platform(Platform.CODEFORCES)
                .contestUrl("https://codeforces.com/contest/999")
                .startTime(BASE_TIME)
                .endTime(BASE_TIME.plusHours(2))
                .durationMinutes(120)
                .status(ContestStatus.UPCOMING)
                .build();

        // Reflectively set the ID for test assertions
        setId(contest, id);
        return contest;
    }

    /** Returns a default {@link ContestFilterRequest} (page 0, size 20). */
    public static ContestFilterRequest defaultFilter() {
        return new ContestFilterRequest();
    }

    private static void setId(Contest contest, Long id) {
        try {
            var field = Contest.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(contest, id);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set contest ID for test", e);
        }
    }
}
