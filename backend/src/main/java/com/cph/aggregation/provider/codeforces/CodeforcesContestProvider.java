package com.cph.aggregation.provider.codeforces;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.ContestProvider;
import com.cph.aggregation.provider.codeforces.dto.CodeforcesContest;
import com.cph.aggregation.provider.codeforces.dto.CodeforcesResponse;
import com.cph.enums.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Codeforces-specific implementation of the {@link ContestProvider} interface.
 *
 * <p>Fetches raw contest list, validates mandatory fields, and maps them
 * to the project's normalized {@link ExternalContest} model.
 */
@Component
public class CodeforcesContestProvider implements ContestProvider {

    private static final Logger log = LoggerFactory.getLogger(CodeforcesContestProvider.class);

    private final CodeforcesClient codeforcesClient;

    /**
     * Constructs the Codeforces contest provider.
     *
     * @param codeforcesClient the client utilized to perform API requests
     */
    public CodeforcesContestProvider(CodeforcesClient codeforcesClient) {
        this.codeforcesClient = codeforcesClient;
    }

    @Override
    public List<ExternalContest> fetchContests() {
        log.info("Starting contest fetch from Codeforces platform");
        CodeforcesResponse response = codeforcesClient.fetchContests();

        List<CodeforcesContest> contests = response.result();
        log.debug("Received {} total contest entries from Codeforces API", contests.size());

        List<ExternalContest> externalContests = contests.stream()
                .filter(this::validateAndLogSkips)
                .map(this::mapToExternalContest)
                .toList();

        log.info("Successfully fetched and normalized {} contests from Codeforces platform",
                externalContests.size());

        return externalContests;
    }

    @Override
    public Platform getPlatform() {
        return Platform.CODEFORCES;
    }

    private boolean validateAndLogSkips(CodeforcesContest contest) {
        if (contest.id() == null) {
            log.warn("Skipping Codeforces contest: missing mandatory field 'id'. Contest detail: {}", contest);
            return false;
        }
        if (contest.name() == null) {
            log.warn("Skipping Codeforces contest (ID: {}): missing mandatory field 'name'.", contest.id());
            return false;
        }
        if (contest.startTimeSeconds() == null) {
            log.warn("Skipping Codeforces contest '{}' (ID: {}): missing mandatory field 'startTimeSeconds'.",
                    contest.name(), contest.id());
            return false;
        }
        if (contest.durationSeconds() == null) {
            log.warn("Skipping Codeforces contest '{}' (ID: {}): missing mandatory field 'durationSeconds'.",
                    contest.name(), contest.id());
            return false;
        }
        return true;
    }

    private ExternalContest mapToExternalContest(CodeforcesContest contest) {
        String providerId = String.valueOf(contest.id());
        String url = "https://codeforces.com/contest/" + contest.id();
        LocalDateTime startTime = LocalDateTime.ofInstant(
                Instant.ofEpochSecond(contest.startTimeSeconds()), ZoneOffset.UTC);
        LocalDateTime endTime = startTime.plusSeconds(contest.durationSeconds());
        int durationMinutes = contest.durationSeconds() / 60;

        return new ExternalContest(
                providerId,
                contest.name(),
                Platform.CODEFORCES,
                url,
                startTime,
                endTime,
                durationMinutes
        );
    }
}
