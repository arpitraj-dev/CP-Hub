package com.cph.aggregation.impl;

import com.cph.aggregation.dto.AggregationResult;
import com.cph.aggregation.dto.ExternalContest;
import com.cph.aggregation.dto.PersistResult;
import com.cph.aggregation.provider.ContestProvider;
import com.cph.aggregation.service.ContestAggregationPersistenceService;
import com.cph.config.AggregationProperties;
import com.cph.enums.Platform;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ContestAggregationServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class ContestAggregationServiceImplTest {

    private static final LocalDateTime FUTURE_START = LocalDateTime.of(2026, 9, 1, 10, 0);
    private static final LocalDateTime FUTURE_END = FUTURE_START.plusHours(2);

    @Mock
    private ContestAggregationPersistenceService persistenceService;

    private AggregationProperties properties;

    @BeforeEach
    void setUp() {
        properties = new AggregationProperties();
        properties.setProviderTimeoutSeconds(5);
    }

    @Test
    @DisplayName("No providers registered returns empty result")
    void aggregateAll_noProviders_returnsEmptyResult() {
        ContestAggregationServiceImpl service = createService(List.of());

        AggregationResult result = service.aggregateAll();

        assertThat(result.totalFetched()).isZero();
        assertThat(result.totalSaved()).isZero();
        assertThat(result.totalUpdated()).isZero();
        assertThat(result.successfulPlatforms()).isEmpty();
        assertThat(result.failedPlatforms()).isEmpty();
        assertThat(result.isFullySuccessful()).isTrue();
        verifyNoInteractions(persistenceService);
    }

    @Test
    @DisplayName("Single successful provider fetches and persists contests")
    void aggregateAll_singleProvider_fetchesAndPersists() {
        ContestProvider cfProvider = createMockProvider(Platform.CODEFORCES,
                List.of(createExternalContest("cf-1", Platform.CODEFORCES)));

        when(persistenceService.persistContests(anyList()))
                .thenReturn(new PersistResult(1, 0, 0));

        ContestAggregationServiceImpl service = createService(List.of(cfProvider));
        AggregationResult result = service.aggregateAll();

        assertThat(result.totalFetched()).isEqualTo(1);
        assertThat(result.totalSaved()).isEqualTo(1);
        assertThat(result.totalUpdated()).isZero();
        assertThat(result.successfulPlatforms()).containsExactly(Platform.CODEFORCES);
        assertThat(result.isFullySuccessful()).isTrue();
        verify(persistenceService).persistContests(anyList());
    }

    @Test
    @DisplayName("Multiple providers aggregate results correctly")
    void aggregateAll_multipleProviders_aggregatesResults() {
        ContestProvider cfProvider = createMockProvider(Platform.CODEFORCES,
                List.of(createExternalContest("cf-1", Platform.CODEFORCES),
                        createExternalContest("cf-2", Platform.CODEFORCES)));

        ContestProvider lcProvider = createMockProvider(Platform.LEETCODE,
                List.of(createExternalContest("lc-1", Platform.LEETCODE)));

        when(persistenceService.persistContests(argThat(list -> list != null && list.size() == 2)))
                .thenReturn(new PersistResult(1, 1, 0));
        when(persistenceService.persistContests(argThat(list -> list != null && list.size() == 1)))
                .thenReturn(new PersistResult(1, 0, 0));

        ContestAggregationServiceImpl service = createService(
                List.of(cfProvider, lcProvider));
        AggregationResult result = service.aggregateAll();

        assertThat(result.totalFetched()).isEqualTo(3);
        assertThat(result.totalSaved()).isEqualTo(2);
        assertThat(result.totalUpdated()).isEqualTo(1);
        assertThat(result.successfulPlatforms())
                .containsExactlyInAnyOrder(Platform.CODEFORCES, Platform.LEETCODE);
        assertThat(result.isFullySuccessful()).isTrue();
    }

    @Test
    @DisplayName("Failed provider is isolated and recorded in result")
    void aggregateAll_oneProviderFails_otherSucceeds() {
        ContestProvider successProvider = createMockProvider(Platform.CODEFORCES,
                List.of(createExternalContest("cf-1", Platform.CODEFORCES)));

        ContestProvider failProvider = mock(ContestProvider.class);
        when(failProvider.getPlatform()).thenReturn(Platform.LEETCODE);
        when(failProvider.fetchContests())
                .thenThrow(new RuntimeException("API unreachable"));

        when(persistenceService.persistContests(anyList()))
                .thenReturn(new PersistResult(1, 0, 0));

        ContestAggregationServiceImpl service = createService(
                List.of(successProvider, failProvider));
        AggregationResult result = service.aggregateAll();

        assertThat(result.totalFetched()).isEqualTo(1);
        assertThat(result.successfulPlatforms()).containsExactly(Platform.CODEFORCES);
        assertThat(result.failedPlatforms()).containsKey(Platform.LEETCODE);
        assertThat(result.isFullySuccessful()).isFalse();
        assertThat(result.totalProviders()).isEqualTo(2);
    }

    @Test
    @DisplayName("Slow provider times out without blocking others")
    void aggregateAll_slowProvider_timesOut() {
        // Reduce timeout to 1 second for test speed
        properties.setProviderTimeoutSeconds(1);

        ContestProvider fastProvider = createMockProvider(Platform.CODEFORCES,
                List.of(createExternalContest("cf-1", Platform.CODEFORCES)));

        ContestProvider slowProvider = mock(ContestProvider.class);
        when(slowProvider.getPlatform()).thenReturn(Platform.LEETCODE);
        when(slowProvider.fetchContests()).thenAnswer(inv -> {
            Thread.sleep(3000);
            return List.of();
        });

        when(persistenceService.persistContests(anyList()))
                .thenReturn(new PersistResult(1, 0, 0));

        ContestAggregationServiceImpl service = createService(
                List.of(fastProvider, slowProvider));
        AggregationResult result = service.aggregateAll();

        assertThat(result.successfulPlatforms()).containsExactly(Platform.CODEFORCES);
        assertThat(result.failedPlatforms()).containsKey(Platform.LEETCODE);
        assertThat(result.failedPlatforms().get(Platform.LEETCODE))
                .contains("TimeoutException");
    }

    @Test
    @DisplayName("AggregationResult reports execution time")
    void aggregateAll_reportsExecutionTime() {
        ContestAggregationServiceImpl service = createService(List.of());
        AggregationResult result = service.aggregateAll();

        assertThat(result.executionTime()).isNotNull();
        assertThat(result.executionTime().isNegative()).isFalse();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private ContestAggregationServiceImpl createService(List<ContestProvider> providers) {
        return new ContestAggregationServiceImpl(
                providers, persistenceService, properties);
    }

    private ContestProvider createMockProvider(
            Platform platform, List<ExternalContest> contests) {
        ContestProvider provider = mock(ContestProvider.class);
        when(provider.getPlatform()).thenReturn(platform);
        when(provider.fetchContests()).thenReturn(contests);
        return provider;
    }

    private ExternalContest createExternalContest(String providerId, Platform platform) {
        return new ExternalContest(
                providerId, "Test Contest", platform,
                "https://example.com/contest/" + providerId,
                FUTURE_START, FUTURE_END, 120);
    }
}
