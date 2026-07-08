package com.cph.aggregation.provider.hackerrank;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.hackerrank.dto.HackerRankContest;
import com.cph.aggregation.provider.hackerrank.dto.HackerRankResponse;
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

@ExtendWith(MockitoExtension.class)
class HackerRankContestProviderTest {

    @Mock
    private HackerRankClient client;

    @InjectMocks
    private HackerRankContestProvider provider;

    @Test
    @DisplayName("Contests are mapped and math calculated correctly")
    void fetchContests_mapsCorrectly() {
        HackerRankContest contest = new HackerRankContest(
                1001, "Test Contest", "test-contest", 1704067200L, 1704074400L // 2024-01-01 00:00:00 to 02:00:00
        );
        HackerRankResponse response = new HackerRankResponse(List.of(contest));

        when(client.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(1);
        ExternalContest mapped = results.get(0);
        assertThat(mapped.providerContestId()).isEqualTo("1001");
        assertThat(mapped.title()).isEqualTo("Test Contest");
        assertThat(mapped.platform()).isEqualTo(Platform.HACKERRANK);
        assertThat(mapped.contestUrl()).isEqualTo("https://www.hackerrank.com/contests/test-contest");
        assertThat(mapped.startTime()).isEqualTo(LocalDateTime.of(2024, 1, 1, 0, 0));
        assertThat(mapped.endTime()).isEqualTo(LocalDateTime.of(2024, 1, 1, 2, 0));
        assertThat(mapped.durationMinutes()).isEqualTo(120);
    }

    @Test
    @DisplayName("Missing mandatory fields are skipped")
    void fetchContests_missingFields_skipped() {
        HackerRankContest missingId = new HackerRankContest(null, "Test", "slug", 1000L, 2000L);
        HackerRankContest valid = new HackerRankContest(1, "Test", "slug", 1000L, 2000L);

        when(client.fetchContests()).thenReturn(new HackerRankResponse(List.of(missingId, valid)));

        List<ExternalContest> results = provider.fetchContests();
        assertThat(results).hasSize(1);
        assertThat(results.get(0).providerContestId()).isEqualTo("1");
    }

    @Test
    @DisplayName("Null models list is handled gracefully")
    void fetchContests_nullModels_emptyList() {
        when(client.fetchContests()).thenReturn(new HackerRankResponse(null));

        List<ExternalContest> results = provider.fetchContests();
        assertThat(results).isEmpty();
    }
}
