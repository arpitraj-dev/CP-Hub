package com.cph.aggregation.provider.leetcode;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.leetcode.dto.LeetCodeContest;
import com.cph.aggregation.provider.leetcode.dto.LeetCodeData;
import com.cph.aggregation.provider.leetcode.dto.LeetCodeResponse;
import com.cph.enums.Platform;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link LeetCodeContestProvider}.
 */
@ExtendWith(MockitoExtension.class)
class LeetCodeContestProviderTest {

    @Mock
    private LeetCodeClient leetCodeClient;

    @InjectMocks
    private LeetCodeContestProvider provider;

    @Test
    @DisplayName("Valid contests are parsed and mapped correctly")
    void fetchContests_validContests_mappedCorrectly() {
        LeetCodeContest contest = new LeetCodeContest(
                "Weekly Contest 371", "weekly-contest-371", 1700000000L, 5400);
        LeetCodeData data = new LeetCodeData(List.of(contest));
        LeetCodeResponse response = new LeetCodeResponse(data, null);

        when(leetCodeClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(1);
        ExternalContest mapped = results.get(0);
        assertThat(mapped.providerContestId()).isEqualTo("weekly-contest-371");
        assertThat(mapped.title()).isEqualTo("Weekly Contest 371");
        assertThat(mapped.platform()).isEqualTo(Platform.LEETCODE);
        assertThat(mapped.contestUrl()).isEqualTo("https://leetcode.com/contest/weekly-contest-371");
        assertThat(mapped.durationMinutes()).isEqualTo(90);

        LocalDateTime expectedStart = LocalDateTime.ofEpochSecond(1700000000L, 0, ZoneOffset.UTC);
        assertThat(mapped.startTime()).isEqualTo(expectedStart);
        assertThat(mapped.endTime()).isEqualTo(expectedStart.plusSeconds(5400));
    }

    @Test
    @DisplayName("Contests missing mandatory fields are skipped with warnings")
    void fetchContests_missingMandatoryFields_areSkipped() {
        LeetCodeContest missingSlug = new LeetCodeContest(
                "Weekly Contest 371", null, 1700000000L, 5400);
        LeetCodeContest blankSlug = new LeetCodeContest(
                "Weekly Contest 372", "  ", 1700000000L, 5400);
        LeetCodeContest missingTitle = new LeetCodeContest(
                null, "weekly-contest-373", 1700000000L, 5400);
        LeetCodeContest missingStart = new LeetCodeContest(
                "Weekly Contest 374", "weekly-contest-374", null, 5400);
        LeetCodeContest missingDuration = new LeetCodeContest(
                "Weekly Contest 375", "weekly-contest-375", 1700000000L, null);
        LeetCodeContest valid = new LeetCodeContest(
                "Weekly Contest 376", "weekly-contest-376", 1700000000L, 5400);

        LeetCodeData data = new LeetCodeData(
                List.of(missingSlug, blankSlug, missingTitle, missingStart, missingDuration, valid));
        LeetCodeResponse response = new LeetCodeResponse(data, null);

        when(leetCodeClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).providerContestId()).isEqualTo("weekly-contest-376");
    }

    @Test
    @DisplayName("Empty contest list returns empty results")
    void fetchContests_emptyList_returnsEmpty() {
        LeetCodeData data = new LeetCodeData(List.of());
        LeetCodeResponse response = new LeetCodeResponse(data, null);
        when(leetCodeClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).isEmpty();
    }
}
