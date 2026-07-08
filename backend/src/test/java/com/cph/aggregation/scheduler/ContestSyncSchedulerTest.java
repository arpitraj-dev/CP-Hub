package com.cph.aggregation.scheduler;

import com.cph.aggregation.ContestAggregationService;
import com.cph.aggregation.dto.AggregationResult;
import com.cph.enums.Platform;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContestSyncSchedulerTest {

    @Mock
    private ContestAggregationService aggregationService;

    @InjectMocks
    private ContestSyncScheduler scheduler;

    @Test
    @DisplayName("Scheduled sync calls aggregateAll and releases lock")
    void syncContests_callsAggregateAll() {
        AggregationResult result = new AggregationResult(
                Duration.ofMillis(100), 10, 5, 2, 0, List.of(Platform.CODEFORCES), Map.of()
        );
        when(aggregationService.aggregateAll()).thenReturn(result);

        scheduler.syncContests();

        verify(aggregationService, times(1)).aggregateAll();
        // Since lock is released, a second call should go through
        scheduler.syncContests();
        verify(aggregationService, times(2)).aggregateAll();
    }

    @Test
    @DisplayName("Overlapping executions are skipped")
    void syncContests_overlappingExecutions_skipped() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        
        when(aggregationService.aggregateAll()).thenAnswer(invocation -> {
            latch.await(2, TimeUnit.SECONDS); // Hold the lock
            return new AggregationResult(Duration.ofMillis(100), 0, 0, 0, 0, List.of(), Map.of());
        });

        ExecutorService executor = Executors.newFixedThreadPool(2);
        
        // Start first sync in background
        executor.submit(() -> scheduler.syncContests());
        
        // Wait a tiny bit to ensure the first thread acquires the lock
        Thread.sleep(100);
        
        // Try to start second sync
        scheduler.syncContests();
        
        // Release the first thread
        latch.countDown();
        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.SECONDS);

        // AggregateAll should have been called only once
        verify(aggregationService, times(1)).aggregateAll();
    }

    @Test
    @DisplayName("Exceptions in aggregation do not crash scheduler and lock is released")
    void syncContests_exception_lockReleased() {
        when(aggregationService.aggregateAll())
                .thenThrow(new RuntimeException("Simulated failure"))
                .thenReturn(new AggregationResult(Duration.ofMillis(10), 0, 0, 0, 0, List.of(), Map.of()));

        // First call should catch exception and release lock
        scheduler.syncContests();
        
        // Second call should succeed because lock was released
        scheduler.syncContests();
        
        verify(aggregationService, times(2)).aggregateAll();
    }
}
