package com.cph.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Provides a {@link Clock} bean for deterministic time-dependent operations.
 *
 * <p>Production code uses {@link Clock#systemUTC()}. Tests can override this
 * bean with a fixed clock for repeatable assertions.
 */
@Configuration
public class ClockConfig {

    /** Supplies UTC-based system clock for the application context. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
