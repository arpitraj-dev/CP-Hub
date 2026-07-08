package com.cph.aggregation.provider.hackerrank;

import com.cph.aggregation.provider.hackerrank.config.HackerRankProperties;
import com.cph.aggregation.provider.hackerrank.dto.HackerRankResponse;
import com.cph.aggregation.provider.hackerrank.exception.HackerRankApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;

/**
 * Client wrapper that communicates with the HackerRank API.
 */
@Component
public class HackerRankClient {

    private static final Logger log = LoggerFactory.getLogger(HackerRankClient.class);

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private final RestClient restClient;

    public HackerRankClient(RestClient.Builder restClientBuilder, HackerRankProperties properties, Environment env) {
        restClientBuilder
                .baseUrl(properties.getUrl())
                .defaultHeader("User-Agent", USER_AGENT);

        if (!Arrays.asList(env.getActiveProfiles()).contains("test")) {
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(properties.getConnectTimeoutMs());
            requestFactory.setReadTimeout(properties.getReadTimeoutMs());
            restClientBuilder.requestFactory(requestFactory);
        }

        this.restClient = restClientBuilder.build();
    }

    @org.springframework.retry.annotation.Retryable(
            value = Exception.class,
            exclude = com.cph.aggregation.exception.RateLimitException.class,
            maxAttemptsExpression = "${app.retry.max-attempts:3}",
            backoff = @org.springframework.retry.annotation.Backoff(
                    delayExpression = "${app.retry.backoff-delay-ms:2000}",
                    multiplierExpression = "${app.retry.backoff-multiplier:2.0}"
            )
    )
    public HackerRankResponse fetchContests() {
        log.info("Executing API request to HackerRank contest list");
        try {
            HackerRankResponse response = restClient.get()
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        if (res.getStatusCode().value() == 429) {
                            log.error("HackerRank API rate limited (HTTP 429). Fast-failing.");
                            throw new com.cph.aggregation.exception.RateLimitException(
                                    "HackerRank API rate limited (HTTP 429 Too Many Requests)");
                        }
                    })
                    .body(HackerRankResponse.class);

            validateResponse(response);
            return response;
        } catch (com.cph.aggregation.exception.RateLimitException e) {
            throw e;
        } catch (HackerRankApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch contests from HackerRank API: {}", e.getMessage(), e);
            throw new HackerRankApiException("HackerRank API call failed", e);
        }
    }

    private void validateResponse(HackerRankResponse response) {
        if (response == null) {
            log.error("HackerRank API returned an empty/null response body");
            throw new HackerRankApiException("HackerRank API returned null response");
        }

        if (response.models() == null) {
            log.error("HackerRank API returned null for models array");
            throw new HackerRankApiException("HackerRank API response models list is null");
        }
    }
}
