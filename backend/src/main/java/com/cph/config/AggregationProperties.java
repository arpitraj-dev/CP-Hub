package com.cph.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Externalised configuration for the contest aggregation subsystem.
 *
 * <p>Bound to the {@code app.aggregation} prefix in {@code application.yml}.
 * All timeouts and tuning knobs for provider execution live here so they can
 * be overridden per environment without code changes.
 */
@Component
@ConfigurationProperties(prefix = "app.aggregation")
public class AggregationProperties {

    /** Maximum seconds to wait for a single provider before timing out. */
    private int providerTimeoutSeconds = 10;

    /** Returns the per-provider timeout in seconds. */
    public int getProviderTimeoutSeconds() {
        return providerTimeoutSeconds;
    }

    /** Sets the per-provider timeout in seconds. */
    public void setProviderTimeoutSeconds(int providerTimeoutSeconds) {
        this.providerTimeoutSeconds = providerTimeoutSeconds;
    }
}
