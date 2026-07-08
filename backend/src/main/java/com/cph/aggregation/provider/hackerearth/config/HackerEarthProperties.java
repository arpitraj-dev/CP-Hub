package com.cph.aggregation.provider.hackerearth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Type-safe configuration properties for the HackerEarth provider.
 */
@Component
@ConfigurationProperties(prefix = "app.provider.hackerearth")
public class HackerEarthProperties {

    private String url = "https://www.hackerearth.com/chrome-extension/events/";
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
