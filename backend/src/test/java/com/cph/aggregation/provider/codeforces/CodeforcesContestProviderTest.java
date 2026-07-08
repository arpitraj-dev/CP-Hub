package com.cph.aggregation.provider.codeforces;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.codeforces.dto.CodeforcesContest;
import com.cph.aggregation.provider.codeforces.dto.CodeforcesResponse;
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
 * Unit tests for {@link CodeforcesContestProvider}.
 */
@ExtendWith(MockitoExtension.class)
class CodeforcesContestProviderTest {

    @Mock
    private CodeforcesClient codeforcesClient;

    @InjectMocks
    private CodeforcesContestProvider provider;

    @Test
    @DisplayName("Valid contests are parsed and mapped correctly")
    void fetchContests_validContests_mappedCorrectly() {
        CodeforcesContest contest = new CodeforcesContest(
                1234, "Round 1", "CF", "BEFORE", false, 7200, 1725184800L, null);
        CodeforcesResponse response = new CodeforcesResponse("OK", null, List.of(contest));

        when(codeforcesClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(1);
        ExternalContest mapped = results.get(0);
        assertThat(mapped.providerContestId()).isEqualTo("1234");
        assertThat(mapped.title()).isEqualTo("Round 1");
        assertThat(mapped.platform()).isEqualTo(Platform.CODEFORCES);
        assertThat(mapped.contestUrl()).isEqualTo("https://codeforces.com/contest/1234");
        assertThat(mapped.durationMinutes()).isEqualTo(120);

        LocalDateTime expectedStart = LocalDateTime.ofEpochSecond(1725184800L, 0, ZoneOffset.UTC);
        assertThat(mapped.startTime()).isEqualTo(expectedStart);
        assertThat(mapped.endTime()).isEqualTo(expectedStart.plusMinutes(120));
    }

    @Test
    @DisplayName("Contests missing mandatory fields are skipped with warnings")
    void fetchContests_missingMandatoryFields_areSkipped() {
        CodeforcesContest missingId = new CodeforcesContest(
                null, "Round 1", "CF", "BEFORE", false, 7200, 1725184800L, null);
        CodeforcesContest missingName = new CodeforcesContest(
                1235, null, "CF", "BEFORE", false, 7200, 1725184800L, null);
        CodeforcesContest missingStart = new CodeforcesContest(
                1236, "Round 3", "CF", "BEFORE", false, 7200, null, null);
        CodeforcesContest missingDuration = new CodeforcesContest(
                1237, "Round 4", "CF", "BEFORE", false, null, 1725184800L, null);
        CodeforcesContest valid = new CodeforcesContest(
                1238, "Round 5", "CF", "BEFORE", false, 3600, 1725184800L, null);

        CodeforcesResponse response = new CodeforcesResponse(
                "OK", null, List.of(missingId, missingName, missingStart, missingDuration, valid));

        when(codeforcesClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).providerContestId()).isEqualTo("1238");
    }

    @Test
    @DisplayName("Empty contest list returns empty results")
    void fetchContests_emptyList_returnsEmpty() {
        CodeforcesResponse response = new CodeforcesResponse("OK", null, List.of());
        when(codeforcesClient.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).isEmpty();
    }
}
