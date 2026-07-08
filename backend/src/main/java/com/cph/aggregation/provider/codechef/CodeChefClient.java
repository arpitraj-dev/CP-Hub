package com.cph.aggregation.provider.codechef;

import com.cph.aggregation.provider.codechef.config.CodeChefProperties;
import com.cph.aggregation.provider.codechef.dto.CodeChefResponse;
import com.cph.aggregation.provider.codechef.exception.CodeChefApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;

/**
 * Client wrapper that communicates with the CodeChef contest list API.
 *
 * <p>Uses Spring 6 {@link RestClient} to perform synchronous HTTP GET calls
 * with timeouts defined in {@link CodeChefProperties}. A browser-like
 * {@code User-Agent} header is set to avoid bot-blocking.
 */
@Component
public class CodeChefClient {

    private static final Logger log = LoggerFactory.getLogger(CodeChefClient.class);

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private final RestClient restClient;

    /**
     * Constructs the CodeChef API client with configured properties.
     *
     * @param restClientBuilder the system-configured builder bean
     * @param properties        CodeChef timeout and URL properties
     * @param env               the Spring environment to check active profiles
     */
    public CodeChefClient(RestClient.Builder restClientBuilder, CodeChefProperties properties, Environment env) {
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
     * Executes a GET request to the CodeChef contest list API.
     *
     * @return the parsed contest list response
     * @throws CodeChefApiException if network, HTTP status, or parsing fail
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
    public CodeChefResponse fetchContests() {
        log.info("Executing API request to CodeChef contest list");
        try {
            CodeChefResponse response = restClient.get()
                    .uri("?sort_by=START&sorting_order=asc&offset=0&mode=all")
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        if (res.getStatusCode().value() == 429) {
                            log.error("CodeChef API rate limited (HTTP 429). Fast-failing.");
                            throw new com.cph.aggregation.exception.RateLimitException(
                                    "CodeChef API rate limited (HTTP 429 Too Many Requests)");
                        }
                    })
                    .body(CodeChefResponse.class);

            validateResponse(response);
            return response;
        } catch (com.cph.aggregation.exception.RateLimitException e) {
            throw e;
        } catch (CodeChefApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch contests from CodeChef API: {}", e.getMessage(), e);
            throw new CodeChefApiException("CodeChef API call failed", e);
        }
    }

    private void validateResponse(CodeChefResponse response) {
        if (response == null) {
            log.error("CodeChef API returned an empty/null response body");
            throw new CodeChefApiException("CodeChef API returned null response");
        }

        if (!"success".equalsIgnoreCase(response.status())) {
            log.error("CodeChef API responded with non-success status: '{}'", response.status());
            throw new CodeChefApiException(
                    "CodeChef API responded with status: " + response.status());
        }

        if (response.presentContests() == null && response.futureContests() == null) {
            log.error("CodeChef API returned null for both present_contests and future_contests");
            throw new CodeChefApiException(
                    "CodeChef API response contest lists are null");
        }
    }
}
