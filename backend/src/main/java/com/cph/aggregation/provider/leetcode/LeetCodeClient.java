package com.cph.aggregation.provider.leetcode;

import com.cph.aggregation.provider.leetcode.config.LeetCodeProperties;
import com.cph.aggregation.provider.leetcode.dto.LeetCodeRequest;
import com.cph.aggregation.provider.leetcode.dto.LeetCodeResponse;
import com.cph.aggregation.provider.leetcode.exception.LeetCodeApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Client wrapper that communicates with the LeetCode GraphQL API.
 *
 * <p>Uses Spring 6 {@link RestClient} to perform synchronous HTTP POST calls
 * with timeouts defined in {@link LeetCodeProperties}. A browser-like
 * {@code User-Agent} header is set to avoid bot-blocking by Cloudflare.
 */
@Component
public class LeetCodeClient {

    private static final Logger log = LoggerFactory.getLogger(LeetCodeClient.class);

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private final RestClient restClient;

    /**
     * Constructs the LeetCode API client with configured properties.
     *
     * @param restClientBuilder the system-configured builder bean
     * @param properties        LeetCode timeout and URL properties
     * @param env               the Spring environment to check active profiles
     */
    public LeetCodeClient(RestClient.Builder restClientBuilder, LeetCodeProperties properties, Environment env) {
        restClientBuilder
                .baseUrl(properties.getUrl())
                .defaultHeader("User-Agent", USER_AGENT);

        // In test profile, do not override the request factory to preserve MockRestServiceServer interception
        if (!Arrays.asList(env.getActiveProfiles()).contains("test")) {
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(properties.getConnectTimeoutMs());
            requestFactory.setReadTimeout(properties.getReadTimeoutMs());
            restClientBuilder.requestFactory(requestFactory);
        }

        this.restClient = restClientBuilder.build();
    }

    /**
     * Executes a POST request to the LeetCode GraphQL API to retrieve upcoming contests.
     *
     * @return the parsed GraphQL response
     * @throws LeetCodeApiException if network, HTTP status, GraphQL errors, or parsing fail
     */
    @org.springframework.retry.annotation.Retryable(
            value = Exception.class,
            exclude = com.cph.aggregation.exception.RateLimitException.class,
            maxAttemptsExpression = "${app.retry.max-attempts:3}",
            backoff = @org.springframework.retry.annotation.Backoff(
                    delayExpression = "${app.retry.backoff-delay-ms:2000}",
                    multiplierExpression = "${app.retry.backoff-multiplier:2.0}"
            )
    )
    public LeetCodeResponse fetchContests() {
        log.info("Executing GraphQL request to LeetCode API");
        try {
            LeetCodeResponse response = restClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(LeetCodeRequest.defaultQuery())
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        if (res.getStatusCode().value() == 429) {
                            log.error("LeetCode API rate limited (HTTP 429). Fast-failing.");
                            throw new com.cph.aggregation.exception.RateLimitException(
                                    "LeetCode API rate limited (HTTP 429 Too Many Requests)");
                        }
                    })
                    .body(LeetCodeResponse.class);

            validateResponse(response);
            return response;
        } catch (com.cph.aggregation.exception.RateLimitException e) {
            throw e;
        } catch (LeetCodeApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch contests from LeetCode API: {}", e.getMessage(), e);
            throw new LeetCodeApiException("LeetCode API call failed", e);
        }
    }

    private void validateResponse(LeetCodeResponse response) {
        if (response == null) {
            log.error("LeetCode API returned an empty/null response body");
            throw new LeetCodeApiException("LeetCode API returned null response");
        }

        if (response.errors() != null && !response.errors().isEmpty()) {
            String errorDetails = response.errors().stream()
                    .map(e -> e.message() != null ? e.message() : "Unknown error")
                    .collect(Collectors.joining("; "));
            log.error("LeetCode GraphQL API returned errors: {}", errorDetails);
            throw new LeetCodeApiException("LeetCode GraphQL errors: " + errorDetails);
        }

        if (response.data() == null) {
            log.error("LeetCode GraphQL API response 'data' field is null");
            throw new LeetCodeApiException("LeetCode API response data is null");
        }

        if (response.data().topTwoContests() == null) {
            log.error("LeetCode GraphQL API response 'topTwoContests' field is null");
            throw new LeetCodeApiException("LeetCode API response topTwoContests list is null");
        }
    }
}
