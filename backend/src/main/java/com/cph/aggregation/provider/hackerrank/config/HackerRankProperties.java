package com.cph.aggregation.provider.hackerrank.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Type-safe configuration properties for the HackerRank provider.
 *
 * <p>Bound to the {@code app.provider.hackerrank} prefix in {@code application.yml}.
 */
@Component
@ConfigurationProperties(prefix = "app.provider.hackerrank")
public class HackerRankProperties {

    private String url = "https://www.hackerrank.com/rest/contests/upcoming";
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 5000;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public void setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }
}
