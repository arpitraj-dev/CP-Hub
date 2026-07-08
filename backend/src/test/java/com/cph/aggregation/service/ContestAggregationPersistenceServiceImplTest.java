package com.cph.aggregation.service;

import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.dto.PersistResult;
import com.cph.aggregation.service.impl.ContestAggregationPersistenceServiceImpl;
import com.cph.entity.Contest;
import com.cph.enums.ContestStatus;
import com.cph.enums.Platform;
import com.cph.repository.ContestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ContestAggregationPersistenceServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class ContestAggregationPersistenceServiceImplTest {

    private static final LocalDateTime FUTURE_START = LocalDateTime.of(2026, 9, 1, 10, 0);
    private static final LocalDateTime FUTURE_END = FUTURE_START.plusHours(2);
    private static final Instant FIXED_INSTANT =
            LocalDateTime.of(2026, 8, 1, 12, 0).toInstant(ZoneOffset.UTC);

    @Mock
    private ContestRepository contestRepository;

    private Clock fixedClock;
    private ContestAggregationPersistenceService persistenceService;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        persistenceService = new ContestAggregationPersistenceServiceImpl(
                contestRepository, fixedClock);
    }

    @Test
    @DisplayName("Empty list produces zero counts")
    void persistContests_emptyList_returnsZeroCounts() {
        PersistResult result = persistenceService.persistContests(List.of());

        assertThat(result.savedCount()).isZero();
        assertThat(result.updatedCount()).isZero();
        verifyNoInteractions(contestRepository);
    }

    @Test
    @DisplayName("New contest is inserted when no match exists by providerContestId")
    void persistContests_newContestWithProviderId_insertsEntity() {
        ExternalContest external = createExternalContest("cf-999", Platform.CODEFORCES);

        when(contestRepository.findByPlatformAndProviderContestId(
                Platform.CODEFORCES, "cf-999")).thenReturn(Optional.empty());
        when(contestRepository.save(any(Contest.class))).thenAnswer(inv -> inv.getArgument(0));

        PersistResult result = persistenceService.persistContests(List.of(external));

        assertThat(result.savedCount()).isEqualTo(1);
        assertThat(result.updatedCount()).isZero();

        ArgumentCaptor<Contest> captor = ArgumentCaptor.forClass(Contest.class);
        verify(contestRepository).save(captor.capture());
        Contest saved = captor.getValue();
        assertThat(saved.getTitle()).isEqualTo("Test Contest");
        assertThat(saved.getProviderContestId()).isEqualTo("cf-999");
        assertThat(saved.getStatus()).isEqualTo(ContestStatus.UPCOMING);
    }

    @Test
    @DisplayName("Existing contest is updated when fields have changed")
    void persistContests_existingContestByProviderId_updatesEntity() {
        ExternalContest external = createExternalContest("cf-999", Platform.CODEFORCES);
        // Change a field in external so they don't match
        external = new ExternalContest(
                external.providerContestId(),
                "New Title",
                external.platform(),
                external.contestUrl(),
                external.startTime(),
                external.endTime(),
                external.durationMinutes()
        );

        Contest existing = Contest.builder()
                .title("Old Title")
                .platform(Platform.CODEFORCES)
                .contestUrl("https://codeforces.com/contest/999")
                .providerContestId("cf-999")
                .startTime(FUTURE_START)
                .endTime(FUTURE_END)
                .durationMinutes(120)
                .status(ContestStatus.UPCOMING)
                .build();

        when(contestRepository.findByPlatformAndProviderContestId(
                Platform.CODEFORCES, "cf-999")).thenReturn(Optional.of(existing));
        when(contestRepository.save(any(Contest.class))).thenAnswer(inv -> inv.getArgument(0));

        PersistResult result = persistenceService.persistContests(List.of(external));

        assertThat(result.savedCount()).isZero();
        assertThat(result.updatedCount()).isEqualTo(1);
        assertThat(result.skippedCount()).isZero();
        assertThat(existing.getTitle()).isEqualTo("New Title");
    }

    @Test
    @DisplayName("Existing contest is skipped when fields have not changed")
    void persistContests_existingContest_identicalFields_skipsUpdate() {
        ExternalContest external = createExternalContest("cf-999", Platform.CODEFORCES);

        Contest existing = Contest.builder()
                .title(external.title())
                .platform(Platform.CODEFORCES)
                .contestUrl(external.contestUrl())
                .providerContestId("cf-999")
                .startTime(external.startTime())
                .endTime(external.endTime())
                .durationMinutes(external.durationMinutes())
                .status(ContestStatus.UPCOMING)
                .build();

        when(contestRepository.findByPlatformAndProviderContestId(
                Platform.CODEFORCES, "cf-999")).thenReturn(Optional.of(existing));

        PersistResult result = persistenceService.persistContests(List.of(external));

        assertThat(result.savedCount()).isZero();
        assertThat(result.updatedCount()).isZero();
        assertThat(result.skippedCount()).isEqualTo(1);
        verify(contestRepository, never()).save(any(Contest.class));
    }

    @Test
    @DisplayName("Falls back to contestUrl lookup when providerContestId is null")
    void persistContests_nullProviderId_fallsBackToUrl() {
        ExternalContest external = new ExternalContest(
                null, "URL Contest", Platform.LEETCODE,
                "https://leetcode.com/contest/42",
                FUTURE_START, FUTURE_END, 120);

        when(contestRepository.findByPlatformAndContestUrl(
                Platform.LEETCODE, "https://leetcode.com/contest/42"))
                .thenReturn(Optional.empty());
        when(contestRepository.save(any(Contest.class))).thenAnswer(inv -> inv.getArgument(0));

        PersistResult result = persistenceService.persistContests(List.of(external));

        assertThat(result.savedCount()).isEqualTo(1);
        verify(contestRepository, never()).findByPlatformAndProviderContestId(any(), any());
        verify(contestRepository).findByPlatformAndContestUrl(
                Platform.LEETCODE, "https://leetcode.com/contest/42");
    }

    @Test
    @DisplayName("Mixed batch correctly counts inserts, updates, and skips")
    void persistContests_mixedBatch_correctCounts() {
        ExternalContest newContest = createExternalContest("new-1", Platform.CODEFORCES);
        ExternalContest changedContest = new ExternalContest("old-1", "New Title", Platform.CODEFORCES,
                "https://codeforces.com/contest/999", FUTURE_START, FUTURE_END, 120);
        ExternalContest skippedContest = createExternalContest("skipped-1", Platform.CODEFORCES);

        Contest existingChanged = Contest.builder()
                .title("Old Title")
                .platform(Platform.CODEFORCES)
                .contestUrl("https://codeforces.com/contest/999")
                .providerContestId("old-1")
                .startTime(FUTURE_START)
                .endTime(FUTURE_END)
                .durationMinutes(120)
                .status(ContestStatus.UPCOMING)
                .build();

        Contest existingSkipped = Contest.builder()
                .title(skippedContest.title())
                .platform(Platform.CODEFORCES)
                .contestUrl(skippedContest.contestUrl())
                .providerContestId("skipped-1")
                .startTime(skippedContest.startTime())
                .endTime(skippedContest.endTime())
                .durationMinutes(skippedContest.durationMinutes())
                .status(ContestStatus.UPCOMING)
                .build();

        when(contestRepository.findByPlatformAndProviderContestId(
                Platform.CODEFORCES, "new-1")).thenReturn(Optional.empty());
        when(contestRepository.findByPlatformAndProviderContestId(
                Platform.CODEFORCES, "old-1")).thenReturn(Optional.of(existingChanged));
        when(contestRepository.findByPlatformAndProviderContestId(
                Platform.CODEFORCES, "skipped-1")).thenReturn(Optional.of(existingSkipped));
        
        when(contestRepository.save(any(Contest.class))).thenAnswer(inv -> inv.getArgument(0));

        PersistResult result = persistenceService.persistContests(
                List.of(newContest, changedContest, skippedContest));

        assertThat(result.savedCount()).isEqualTo(1);
        assertThat(result.updatedCount()).isEqualTo(1);
        assertThat(result.skippedCount()).isEqualTo(1);
        assertThat(result.totalProcessed()).isEqualTo(3);
        verify(contestRepository, times(2)).save(any(Contest.class));
    }

    @Test
    @DisplayName("Status is derived correctly relative to the injected clock")
    void persistContests_deriveStatusFromClock() {
        // Contest that starts in the past and ends in the future → LIVE
        LocalDateTime pastStart = LocalDateTime.of(2026, 7, 1, 10, 0);
        LocalDateTime futureEnd = LocalDateTime.of(2026, 9, 1, 10, 0);

        ExternalContest liveContest = new ExternalContest(
                "live-1", "Live Contest", Platform.CODECHEF,
                "https://codechef.com/contest/1",
                pastStart, futureEnd, 120);

        when(contestRepository.findByPlatformAndProviderContestId(
                Platform.CODECHEF, "live-1")).thenReturn(Optional.empty());
        when(contestRepository.save(any(Contest.class))).thenAnswer(inv -> inv.getArgument(0));

        persistenceService.persistContests(List.of(liveContest));

        ArgumentCaptor<Contest> captor = ArgumentCaptor.forClass(Contest.class);
        verify(contestRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(ContestStatus.LIVE);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private ExternalContest createExternalContest(String providerId, Platform platform) {
        return new ExternalContest(
                providerId, "Test Contest", platform,
                "https://codeforces.com/contest/999",
                FUTURE_START, FUTURE_END, 120);
    }
}
