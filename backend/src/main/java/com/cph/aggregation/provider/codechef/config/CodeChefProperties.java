package com.cph.aggregation.provider.codechef.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Type-safe configuration properties for the CodeChef provider.
 *
 * <p>Bound to the {@code app.provider.codechef} prefix in {@code application.yml}.
 */
@Component
@ConfigurationProperties(prefix = "app.provider.codechef")
public class CodeChefProperties {

    private String url = "https://www.codechef.com/api/list/contests/all";
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 5000;

    /**
     * Gets the base URL of the CodeChef contest list API.
     *
     * @return the base URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the base URL of the CodeChef contest list API.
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
