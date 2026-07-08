package com.cph.aggregation.mapper;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.entity.Contest;
import com.cph.enums.ContestStatus;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Stateless utility that converts {@link ExternalContest} records into
 * persistent {@link Contest} entities.
 *
 * <p>Status derivation is deterministic: it uses the supplied {@link Clock}
 * rather than calling {@code LocalDateTime.now()} directly, making all
 * conversions reproducible in tests.
 */
public final class ExternalContestMapper {

    private ExternalContestMapper() {
        // Utility class — no instantiation
    }

    /**
     * Creates a new {@link Contest} entity from an external contest record.
     *
     * @param external the normalised external contest data
     * @param clock    clock used to derive the current contest status
     * @return a new, detached entity ready for persistence
     */
    public static Contest toNewEntity(ExternalContest external, Clock clock) {
        return Contest.builder()
                .title(external.title())
                .platform(external.platform())
                .contestUrl(external.contestUrl())
                .providerContestId(external.providerContestId())
                .startTime(external.startTime())
                .endTime(external.endTime())
                .durationMinutes(external.durationMinutes())
                .status(deriveStatus(external, clock))
                .build();
    }

    /**
     * Updates an existing entity's mutable fields from fresh external data.
     *
     * @param existing the managed entity to update
     * @param external the latest normalised data from the provider
     * @param clock    clock used to derive the current contest status
     */
    public static void updateEntity(Contest existing, ExternalContest external, Clock clock) {
        existing.setTitle(external.title());
        existing.setContestUrl(external.contestUrl());
        existing.setProviderContestId(external.providerContestId());
        existing.setStartTime(external.startTime());
        existing.setEndTime(external.endTime());
        existing.setDurationMinutes(external.durationMinutes());
        existing.setStatus(deriveStatus(external, clock));
    }

    /**
     * Derives the temporal status of a contest relative to the given clock.
     *
     * @param external the external contest record
     * @param clock    the clock providing "now"
     * @return the derived {@link ContestStatus}
     */
    public static ContestStatus deriveStatus(ExternalContest external, Clock clock) {
        LocalDateTime now = LocalDateTime.now(clock);
        if (now.isBefore(external.startTime())) {
            return ContestStatus.UPCOMING;
        } else if (now.isBefore(external.endTime())) {
            return ContestStatus.LIVE;
        }
        return ContestStatus.FINISHED;
    }
}
