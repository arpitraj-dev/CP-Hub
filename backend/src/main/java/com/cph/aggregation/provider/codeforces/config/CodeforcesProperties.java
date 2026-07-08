package com.cph.aggregation.provider.codeforces.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Type-safe configuration properties for the Codeforces provider.
 *
 * <p>Bound to the {@code app.provider.codeforces} prefix in {@code application.yml}.
 */
@Component
@ConfigurationProperties(prefix = "app.provider.codeforces")
public class CodeforcesProperties {

    private String url = "https://codeforces.com/api";
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 5000;

    /**
     * Gets the base URL of the Codeforces API.
     *
     * @return the base URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the base URL of the Codeforces API.
     *
     * @param url the base URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Gets the connection timeout in milliseconds.
     *
     * @return the connection timeout
     */
    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    /**
     * Sets the connection timeout in milliseconds.
     *
     * @param connectTimeoutMs the connection timeout
     */
    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    /**
     * Gets the read timeout in milliseconds.
     *
     * @return the read timeout
     */
    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    /**
     * Sets the read timeout in milliseconds.
     *
     * @param readTimeoutMs the read timeout
     */
    public void setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }
}
