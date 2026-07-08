package com.cph.aggregation.provider.codechef;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.ContestProvider;
import com.cph.aggregation.provider.codechef.dto.CodeChefContest;
import com.cph.aggregation.provider.codechef.dto.CodeChefResponse;
import com.cph.enums.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/**
 * CodeChef-specific implementation of the {@link ContestProvider} interface.
 *
 * <p>Fetches raw contest data via the CodeChef REST API, merges present and
 * future contest lists, validates mandatory fields, and maps valid entries
 * to the project's normalized {@link ExternalContest} model.
 * All CodeChef-specific URL construction and mapping logic is contained here.
 */
@Component
public class CodeChefContestProvider implements ContestProvider {

    private static final Logger log = LoggerFactory.getLogger(CodeChefContestProvider.class);

    private static final String CODECHEF_CONTEST_URL_PREFIX = "https://www.codechef.com/";

    private final CodeChefClient codeChefClient;

    /**
     * Constructs the CodeChef contest provider.
     *
     * @param codeChefClient the client utilized to perform API requests
     */
    public CodeChefContestProvider(CodeChefClient codeChefClient) {
        this.codeChefClient = codeChefClient;
    }

    @Override
    public List<ExternalContest> fetchContests() {
        log.info("Starting contest fetch from CodeChef platform");
        CodeChefResponse response = codeChefClient.fetchContests();

        List<CodeChefContest> present = response.presentContests() != null
                ? response.presentContests() : Collections.emptyList();
        List<CodeChefContest> future = response.futureContests() != null
                ? response.futureContests() : Collections.emptyList();

        List<CodeChefContest> allContests = Stream.concat(present.stream(), future.stream()).toList();
        log.debug("Received {} contest entries from CodeChef API (present={}, future={})",
                allContests.size(), present.size(), future.size());

        List<ExternalContest> externalContests = allContests.stream()
                .filter(this::validateAndLogSkips)
                .map(this::mapToExternalContest)
                .toList();

        log.info("Successfully fetched and normalized {} contests from CodeChef platform",
                externalContests.size());

        return externalContests;
    }

    @Override
    public Platform getPlatform() {
        return Platform.CODECHEF;
    }

    private boolean validateAndLogSkips(CodeChefContest contest) {
        if (contest.contestCode() == null || contest.contestCode().isBlank()) {
            log.warn("Skipping CodeChef contest: missing mandatory field 'contest_code'. Contest detail: {}",
                    contest);
            return false;
        }
        if (contest.contestName() == null || contest.contestName().isBlank()) {
            log.warn("Skipping CodeChef contest (code: {}): missing mandatory field 'contest_name'.",
                    contest.contestCode());
            return false;
        }
        if (contest.contestStartDateIso() == null || contest.contestStartDateIso().isBlank()) {
            log.warn("Skipping CodeChef contest '{}' (code: {}): missing mandatory field 'contest_start_date_iso'.",
                    contest.contestName(), contest.contestCode());
            return false;
        }
        if (contest.contestEndDateIso() == null || contest.contestEndDateIso().isBlank()) {
            log.warn("Skipping CodeChef contest '{}' (code: {}): missing mandatory field 'contest_end_date_iso'.",
                    contest.contestName(), contest.contestCode());
            return false;
        }
        if (contest.contestDuration() == null || contest.contestDuration().isBlank()) {
            log.warn("Skipping CodeChef contest '{}' (code: {}): missing mandatory field 'contest_duration'.",
                    contest.contestName(), contest.contestCode());
            return false;
        }
        return true;
    }

    private ExternalContest mapToExternalContest(CodeChefContest contest) {
        String url = CODECHEF_CONTEST_URL_PREFIX + contest.contestCode();

        LocalDateTime startTime = parseIsoToUtc(contest.contestStartDateIso());
        LocalDateTime endTime = parseIsoToUtc(contest.contestEndDateIso());
        int durationMinutes = Integer.parseInt(contest.contestDuration());

        return new ExternalContest(
                contest.contestCode(),
                contest.contestName(),
                Platform.CODECHEF,
                url,
                startTime,
                endTime,
                durationMinutes
        );
    }

    /**
     * Parses an ISO 8601 timestamp with offset and converts to UTC LocalDateTime.
     *
     * @param isoTimestamp the ISO 8601 string (e.g., "2026-07-08T20:00:00+05:30")
     * @return the equivalent UTC LocalDateTime
     */
    private LocalDateTime parseIsoToUtc(String isoTimestamp) {
        OffsetDateTime offsetDateTime = OffsetDateTime.parse(isoTimestamp);
        return offsetDateTime.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }
}
