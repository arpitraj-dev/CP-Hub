package com.cph.aggregation.provider.hackerearth;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.provider.hackerearth.dto.HackerEarthContest;
import com.cph.aggregation.provider.hackerearth.dto.HackerEarthResponse;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HackerEarthContestProviderTest {

    @Mock
    private HackerEarthClient client;

    @InjectMocks
    private HackerEarthContestProvider provider;

    @Test
    @DisplayName("Contests are mapped and math calculated correctly")
    void fetchContests_mapsCorrectly() {
        HackerEarthContest contest = new HackerEarthContest(
                "Turing Hiring Challenge", "https://turing.com", "UPCOMING",
                "2026-06-08 16:30:00+00:00", "2026-06-08 18:30:00+00:00", "Competitive"
        );
        HackerEarthResponse response = new HackerEarthResponse(List.of(contest));

        when(client.fetchContests()).thenReturn(response);

        List<ExternalContest> results = provider.fetchContests();

        assertThat(results).hasSize(1);
        ExternalContest mapped = results.get(0);
        assertThat(mapped.providerContestId()).isEqualTo("https://turing.com");
        assertThat(mapped.title()).isEqualTo("Turing Hiring Challenge");
        assertThat(mapped.platform()).isEqualTo(Platform.HACKEREARTH);
        assertThat(mapped.contestUrl()).isEqualTo("https://turing.com");
        assertThat(mapped.startTime()).isEqualTo(LocalDateTime.of(2026, 6, 8, 16, 30));
        assertThat(mapped.endTime()).isEqualTo(LocalDateTime.of(2026, 6, 8, 18, 30));
        assertThat(mapped.durationMinutes()).isEqualTo(120);
    }

    @Test
    @DisplayName("Missing mandatory fields are skipped")
    void fetchContests_missingFields_skipped() {
        HackerEarthContest missingUrl = new HackerEarthContest(null, "Test", "UPCOMING", "2026-06-08 16:30:00+00:00", "2026-06-08 18:30:00+00:00", "Competitive");
        HackerEarthContest valid = new HackerEarthContest("Test", "http://valid.com", "UPCOMING", "2026-06-08 16:30:00+00:00", "2026-06-08 18:30:00+00:00", "Competitive");

        when(client.fetchContests()).thenReturn(new HackerEarthResponse(List.of(missingUrl, valid)));

        List<ExternalContest> results = provider.fetchContests();
        assertThat(results).hasSize(1);
        assertThat(results.get(0).providerContestId()).isEqualTo("http://valid.com");
    }

    @Test
    @DisplayName("Invalid timestamp format throws exception")
    void fetchContests_invalidTimestamp_throwsException() {
        HackerEarthContest invalidDate = new HackerEarthContest("Test", "http://invalid.com", "UPCOMING", "InvalidDate", "2026-06-08 18:30:00+00:00", "Competitive");

        when(client.fetchContests()).thenReturn(new HackerEarthResponse(List.of(invalidDate)));

        assertThatThrownBy(() -> provider.fetchContests())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid HackerEarth timestamp format");
    }

    @Test
    @DisplayName("Null models list is handled gracefully")
    void fetchContests_nullModels_emptyList() {
        when(client.fetchContests()).thenReturn(new HackerEarthResponse(null));

        List<ExternalContest> results = provider.fetchContests();
        assertThat(results).isEmpty();
    }
}
