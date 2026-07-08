package com.cph.aggregation.provider.hackerrank;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.ContestProvider;
import com.cph.aggregation.provider.hackerrank.dto.HackerRankContest;
import com.cph.aggregation.provider.hackerrank.dto.HackerRankResponse;
import com.cph.enums.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

/**
 * HackerRank implementation of the {@link ContestProvider} interface.
 */
@Component
public class HackerRankContestProvider implements ContestProvider {

    private static final Logger log = LoggerFactory.getLogger(HackerRankContestProvider.class);
    private static final String HACKERRANK_URL_PREFIX = "https://www.hackerrank.com/contests/";

    private final HackerRankClient client;

    public HackerRankContestProvider(HackerRankClient client) {
        this.client = client;
    }

    @Override
    public List<ExternalContest> fetchContests() {
        log.info("Starting contest fetch from HackerRank platform");
        HackerRankResponse response = client.fetchContests();

        List<HackerRankContest> models = response.models() != null ? response.models() : Collections.emptyList();
        log.debug("Received {} contest entries from HackerRank API", models.size());

        List<ExternalContest> externalContests = models.stream()
                .filter(this::validateAndLogSkips)
                .map(this::mapToExternalContest)
                .toList();

        log.info("Successfully fetched and normalized {} contests from HackerRank platform", externalContests.size());
        return externalContests;
    }

    @Override
    public Platform getPlatform() {
        return Platform.HACKERRANK;
    }

    private boolean validateAndLogSkips(HackerRankContest contest) {
        if (contest.id() == null) {
            log.warn("Skipping HackerRank contest: missing mandatory field 'id'. Detail: {}", contest);
            return false;
        }
        if (contest.name() == null || contest.name().isBlank()) {
            log.warn("Skipping HackerRank contest (id: {}): missing mandatory field 'name'.", contest.id());
            return false;
        }
        if (contest.slug() == null || contest.slug().isBlank()) {
            log.warn("Skipping HackerRank contest (id: {}): missing mandatory field 'slug'.", contest.id());
            return false;
        }
        if (contest.epochStarttime() == null) {
            log.warn("Skipping HackerRank contest (id: {}): missing mandatory field 'epoch_starttime'.", contest.id());
            return false;
        }
        if (contest.epochEndtime() == null) {
            log.warn("Skipping HackerRank contest (id: {}): missing mandatory field 'epoch_endtime'.", contest.id());
            return false;
        }
        return true;
    }

    private ExternalContest mapToExternalContest(HackerRankContest contest) {
        String url = HACKERRANK_URL_PREFIX + contest.slug();
        LocalDateTime startTime = Instant.ofEpochSecond(contest.epochStarttime()).atZone(ZoneOffset.UTC).toLocalDateTime();
        LocalDateTime endTime = Instant.ofEpochSecond(contest.epochEndtime()).atZone(ZoneOffset.UTC).toLocalDateTime();
        int durationMinutes = (int) ((contest.epochEndtime() - contest.epochStarttime()) / 60);

        return new ExternalContest(
                String.valueOf(contest.id()),
                contest.name(),
                Platform.HACKERRANK,
                url,
                startTime,
                endTime,
                durationMinutes
        );
    }
}
