package com.cph.aggregation.provider.codechef;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.codechef.dto.CodeChefContest;
import com.cph.aggregation.provider.codechef.dto.CodeChefResponse;
import com.cph.enums.Platform;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CodeChefContestProvider}.
 */
@ExtendWith(MockitoExtension.class)
class CodeChefContestProviderTest {

    @Mock
    private CodeChefClient codeChefClient;

    @InjectMocks
    private CodeChefContestProvider provider;

    @Test
    @DisplayName("Present and future contests are merged and mapped correctly")
    void fetchContests_mergesAndMapsCorrectly() {
        CodeChefContest present = new CodeChefContest(
                "LIVE100", "Live Contest 100",
                "2026-07-08T20:00:00+05:30", "2026-07-08T22:00:00+05:30", "120");
        CodeChefContest future = new CodeChefContest(
                "START247", "Starters 247",
                "2026-07-15T20:00:00+05:30", "2026-07-15T22:00:00+05:30", "120");
        CodeChefResponse response = new CodeChefResponse("success", List.of(present), List.of(future));

        when(codeChefClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(2);

        // Verify present contest mapping
        ExternalContest mappedPresent = results.get(0);
        assertThat(mappedPresent.providerContestId()).isEqualTo("LIVE100");
        assertThat(mappedPresent.title()).isEqualTo("Live Contest 100");
        assertThat(mappedPresent.platform()).isEqualTo(Platform.CODECHEF);
        assertThat(mappedPresent.contestUrl()).isEqualTo("https://www.codechef.com/LIVE100");
        assertThat(mappedPresent.durationMinutes()).isEqualTo(120);

        // Verify future contest mapping
        ExternalContest mappedFuture = results.get(1);
        assertThat(mappedFuture.providerContestId()).isEqualTo("START247");
        assertThat(mappedFuture.contestUrl()).isEqualTo("https://www.codechef.com/START247");
    }

    @Test
    @DisplayName("ISO 8601 timestamps with offset are converted to UTC correctly")
    void fetchContests_timestampsConvertedToUtc() {
        // +05:30 offset: 20:00 IST = 14:30 UTC
        CodeChefContest contest = new CodeChefContest(
                "START246", "Starters 246",
                "2026-07-08T20:00:00+05:30", "2026-07-08T22:00:00+05:30", "120");
        CodeChefResponse response = new CodeChefResponse("success", List.of(), List.of(contest));

        when(codeChefClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(1);
        ExternalContest mapped = results.get(0);
        assertThat(mapped.startTime()).isEqualTo(LocalDateTime.of(2026, 7, 8, 14, 30, 0));
        assertThat(mapped.endTime()).isEqualTo(LocalDateTime.of(2026, 7, 8, 16, 30, 0));
    }

    @Test
    @DisplayName("Contests missing mandatory fields are skipped with warnings")
    void fetchContests_missingMandatoryFields_areSkipped() {
        CodeChefContest missingCode = new CodeChefContest(
                null, "Contest 1",
                "2026-07-08T20:00:00+05:30", "2026-07-08T22:00:00+05:30", "120");
        CodeChefContest blankCode = new CodeChefContest(
                "  ", "Contest 2",
                "2026-07-08T20:00:00+05:30", "2026-07-08T22:00:00+05:30", "120");
        CodeChefContest missingName = new CodeChefContest(
                "CODE1", null,
                "2026-07-08T20:00:00+05:30", "2026-07-08T22:00:00+05:30", "120");
        CodeChefContest missingStart = new CodeChefContest(
                "CODE2", "Contest 3",
                null, "2026-07-08T22:00:00+05:30", "120");
        CodeChefContest missingEnd = new CodeChefContest(
                "CODE3", "Contest 4",
                "2026-07-08T20:00:00+05:30", null, "120");
        CodeChefContest missingDuration = new CodeChefContest(
                "CODE4", "Contest 5",
                "2026-07-08T20:00:00+05:30", "2026-07-08T22:00:00+05:30", null);
        CodeChefContest valid = new CodeChefContest(
                "VALID1", "Valid Contest",
                "2026-07-08T20:00:00+05:30", "2026-07-08T22:00:00+05:30", "120");

        CodeChefResponse response = new CodeChefResponse("success",
                List.of(missingCode, blankCode, missingName),
                List.of(missingStart, missingEnd, missingDuration, valid));

        when(codeChefClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).providerContestId()).isEqualTo("VALID1");
    }

    @Test
    @DisplayName("Empty contest lists return empty results")
    void fetchContests_emptyLists_returnsEmpty() {
        CodeChefResponse response = new CodeChefResponse("success", List.of(), List.of());
        when(codeChefClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("Null present_contests list is handled gracefully")
    void fetchContests_nullPresentContests_handledGracefully() {
        CodeChefContest future = new CodeChefContest(
                "START248", "Starters 248",
                "2026-07-22T20:00:00+05:30", "2026-07-22T22:00:00+05:30", "120");
        CodeChefResponse response = new CodeChefResponse("success", null, List.of(future));

        when(codeChefClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).providerContestId()).isEqualTo("START248");
    }
}
