package com.cph.aggregation.provider.leetcode;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.ContestProvider;
import com.cph.aggregation.provider.leetcode.dto.LeetCodeContest;
import com.cph.aggregation.provider.leetcode.dto.LeetCodeResponse;
import com.cph.enums.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * LeetCode-specific implementation of the {@link ContestProvider} interface.
 *
 * <p>Fetches raw contest data via the GraphQL API, validates mandatory fields,
 * and maps valid entries to the project's normalized {@link ExternalContest} model.
 * All LeetCode-specific URL construction and mapping logic is contained here.
 */
@Component
public class LeetCodeContestProvider implements ContestProvider {

    private static final Logger log = LoggerFactory.getLogger(LeetCodeContestProvider.class);

    private static final String LEETCODE_CONTEST_URL_PREFIX = "https://leetcode.com/contest/";

    private final LeetCodeClient leetCodeClient;

    /**
     * Constructs the LeetCode contest provider.
     *
     * @param leetCodeClient the client utilized to perform GraphQL API requests
     */
    public LeetCodeContestProvider(LeetCodeClient leetCodeClient) {
        this.leetCodeClient = leetCodeClient;
    }

    @Override
    public List<ExternalContest> fetchContests() {
        log.info("Starting contest fetch from LeetCode platform");
        LeetCodeResponse response = leetCodeClient.fetchContests();

        List<LeetCodeContest> contests = response.data().topTwoContests();
        log.debug("Received {} contest entries from LeetCode API", contests.size());

        List<ExternalContest> externalContests = contests.stream()
                .filter(this::validateAndLogSkips)
                .map(this::mapToExternalContest)
                .toList();

        log.info("Successfully fetched and normalized {} contests from LeetCode platform",
                externalContests.size());

        return externalContests;
    }

    @Override
    public Platform getPlatform() {
        return Platform.LEETCODE;
    }

    private boolean validateAndLogSkips(LeetCodeContest contest) {
        if (contest.titleSlug() == null || contest.titleSlug().isBlank()) {
            log.warn("Skipping LeetCode contest: missing mandatory field 'titleSlug'. Contest detail: {}", contest);
            return false;
        }
        if (contest.title() == null || contest.title().isBlank()) {
            log.warn("Skipping LeetCode contest (slug: {}): missing mandatory field 'title'.", contest.titleSlug());
            return false;
        }
        if (contest.startTime() == null) {
            log.warn("Skipping LeetCode contest '{}' (slug: {}): missing mandatory field 'startTime'.",
                    contest.title(), contest.titleSlug());
            return false;
        }
        if (contest.duration() == null) {
            log.warn("Skipping LeetCode contest '{}' (slug: {}): missing mandatory field 'duration'.",
                    contest.title(), contest.titleSlug());
            return false;
        }
        return true;
    }

    private ExternalContest mapToExternalContest(LeetCodeContest contest) {
        String url = LEETCODE_CONTEST_URL_PREFIX + contest.titleSlug();
        LocalDateTime startTime = LocalDateTime.ofInstant(
                Instant.ofEpochSecond(contest.startTime()), ZoneOffset.UTC);
        LocalDateTime endTime = startTime.plusSeconds(contest.duration());
        int durationMinutes = contest.duration() / 60;

        return new ExternalContest(
                contest.titleSlug(),
                contest.title(),
                Platform.LEETCODE,
                url,
                startTime,
                endTime,
                durationMinutes
        );
    }
}
