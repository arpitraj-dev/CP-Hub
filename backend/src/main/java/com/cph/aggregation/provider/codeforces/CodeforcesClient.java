package com.cph.aggregation.provider.codeforces;

import com.cph.aggregation.provider.codeforces.config.CodeforcesProperties;
import com.cph.aggregation.provider.codeforces.dto.CodeforcesResponse;
import com.cph.aggregation.provider.codeforces.exception.CodeforcesApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;

/**
 * Client wrapper that communicates with the official Codeforces API.
 *
 * <p>Uses Spring 6 {@link RestClient} to perform synchronous HTTP calls
 * with timeouts defined in {@link CodeforcesProperties}.
 */
@Component
public class CodeforcesClient {

    private static final Logger log = LoggerFactory.getLogger(CodeforcesClient.class);

    private final RestClient restClient;

    /**
     * Constructs the Codeforces API client with configured properties.
     *
     * @param restClientBuilder the system-configured builder bean
     * @param properties        Codeforces timeout and URL properties
     * @param env               the Spring environment to check active profiles
     */
    public CodeforcesClient(RestClient.Builder restClientBuilder, CodeforcesProperties properties, Environment env) {
        restClientBuilder.baseUrl(properties.getUrl());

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
     * Executes GET request to /contest.list on Codeforces API.
     *
     * @return the mapped response
     * @throws CodeforcesApiException if network, response status, or parsing fail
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
    public CodeforcesResponse fetchContests() {
        log.info("Executing API request to Codeforces contest.list");
        try {
            CodeforcesResponse response = restClient.get()
                    .uri("/contest.list")
                    .retrieve()
                    .onStatus(org.springframework.http.HttpStatusCode::is4xxClientError, (req, res) -> {
                        if (res.getStatusCode().value() == 429) {
                            log.error("Codeforces API rate limited (HTTP 429). Fast-failing.");
                            throw new com.cph.aggregation.exception.RateLimitException(
                                    "Codeforces API rate limited (HTTP 429 Too Many Requests)");
                        }
                    })
                    .body(CodeforcesResponse.class);

            if (response == null) {
                log.error("Codeforces API returned an empty/null response body");
                throw new CodeforcesApiException("Codeforces API returned null response");
            }

            if (!"OK".equalsIgnoreCase(response.status())) {
                String comment = response.comment() != null ? response.comment() : "No error detail comment";
                log.error("Codeforces API failed with status '{}': {}", response.status(), comment);
                throw new CodeforcesApiException("Codeforces API responded with status: " + response.status() + " - " + comment);
            }

            if (response.result() == null) {
                log.error("Codeforces API returned status OK but 'result' field was null");
                throw new CodeforcesApiException("Codeforces API response result list is null");
            }

            return response;
        } catch (com.cph.aggregation.exception.RateLimitException e) {
            throw e;
        } catch (Exception e) {
            if (e instanceof CodeforcesApiException) {
                throw (CodeforcesApiException) e;
            }
            log.error("Failed to fetch contests from Codeforces API: {}", e.getMessage(), e);
            throw new CodeforcesApiException("Codeforces API call failed", e);
        }
    }
}
