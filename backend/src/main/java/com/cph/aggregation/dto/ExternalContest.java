package com.cph.aggregation.dto;

import com.cph.enums.Platform;

import java.time.LocalDateTime;

/**
 * Normalized, platform-agnostic representation of a contest fetched from an
 * external provider.
 *
 * <p>This is an immutable data-transfer record that sits between the raw
 * provider response and the persistent {@link com.cph.entity.Contest} entity.
 * Every {@link com.cph.aggregation.provider.ContestProvider} must map its
 * platform-specific response into this common shape.
 *
 * @param providerContestId platform-specific stable identifier (nullable;
 *                          URL is used as fallback when absent)
 * @param title             human-readable contest name
 * @param platform          the originating platform
 * @param contestUrl        direct URL to the contest page
 * @param startTime         scheduled start time (UTC)
 * @param endTime           scheduled end time (UTC)
 * @param durationMinutes   contest duration in minutes
 */
public record ExternalContest(
        String providerContestId,
        String title,
        Platform platform,
        String contestUrl,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Integer durationMinutes
) {}
