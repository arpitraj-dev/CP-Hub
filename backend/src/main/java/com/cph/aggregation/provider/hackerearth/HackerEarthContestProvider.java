package com.cph.aggregation.provider.hackerearth;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.ContestProvider;
import com.cph.aggregation.provider.hackerearth.dto.HackerEarthContest;
import com.cph.aggregation.provider.hackerearth.dto.HackerEarthResponse;
import com.cph.enums.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

/**
 * HackerEarth implementation of the {@link ContestProvider} interface.
 */
@Component
public class HackerEarthContestProvider implements ContestProvider {

    private static final Logger log = LoggerFactory.getLogger(HackerEarthContestProvider.class);
    
    // HackerEarth timestamps are formatted like "2026-06-08 16:30:00+00:00"
    private static final DateTimeFormatter HE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ssXXX");

    private final HackerEarthClient client;

    public HackerEarthContestProvider(HackerEarthClient client) {
        this.client = client;
    }

    @Override
    public List<ExternalContest> fetchContests() {
        log.info("Starting contest fetch from HackerEarth platform");
        HackerEarthResponse response = client.fetchContests();

        List<HackerEarthContest> models = response.response() != null ? response.response() : Collections.emptyList();
        log.debug("Received {} contest entries from HackerEarth API", models.size());

        List<ExternalContest> externalContests = models.stream()
                .filter(this::validateAndLogSkips)
                .map(this::mapToExternalContest)
                .toList();

        log.info("Successfully fetched and normalized {} contests from HackerEarth platform", externalContests.size());
        return externalContests;
    }

    @Override
    public Platform getPlatform() {
        return Platform.HACKEREARTH;
    }

    private boolean validateAndLogSkips(HackerEarthContest contest) {
        if (contest.url() == null || contest.url().isBlank()) {
            log.warn("Skipping HackerEarth contest: missing mandatory field 'url' (used as ID). Detail: {}", contest);
            return false;
        }
        if (contest.title() == null || contest.title().isBlank()) {
            log.warn("Skipping HackerEarth contest (url: {}): missing mandatory field 'title'.", contest.url());
            return false;
        }
        if (contest.startUtcTz() == null || contest.startUtcTz().isBlank()) {
            log.warn("Skipping HackerEarth contest (url: {}): missing mandatory field 'start_utc_tz'.", contest.url());
            return false;
        }
        if (contest.endUtcTz() == null || contest.endUtcTz().isBlank()) {
            log.warn("Skipping HackerEarth contest (url: {}): missing mandatory field 'end_utc_tz'.", contest.url());
            return false;
        }
        return true;
    }

    private ExternalContest mapToExternalContest(HackerEarthContest contest) {
        LocalDateTime startTime = parseTimestamp(contest.startUtcTz());
        LocalDateTime endTime = parseTimestamp(contest.endUtcTz());
        int durationMinutes = (int) Duration.between(startTime, endTime).toMinutes();

        return new ExternalContest(
                contest.url(), // URL serves as unique ID for HackerEarth
                contest.title(),
                Platform.HACKEREARTH,
                contest.url(),
                startTime,
                endTime,
                durationMinutes
        );
    }

    private LocalDateTime parseTimestamp(String timestamp) {
        try {
            return LocalDateTime.parse(timestamp, HE_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            log.error("Failed to parse HackerEarth timestamp: {}", timestamp, e);
            throw new IllegalArgumentException("Invalid HackerEarth timestamp format: " + timestamp, e);
        }
    }
}
