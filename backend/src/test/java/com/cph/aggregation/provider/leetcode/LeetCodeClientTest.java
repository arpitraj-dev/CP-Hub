package com.cph.aggregation.provider.leetcode;

import com.cph.aggregation.provider.leetcode.config.LeetCodeProperties;
import com.cph.aggregation.provider.leetcode.dto.LeetCodeResponse;
import com.cph.aggregation.provider.leetcode.exception.LeetCodeApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Unit tests for {@link LeetCodeClient} using a Mock Rest Service Server.
 */
@RestClientTest(components = {LeetCodeClient.class, LeetCodeProperties.class})
@ActiveProfiles("test")
class LeetCodeClientTest {

    @Autowired
    private LeetCodeClient leetCodeClient;

    @Autowired
    private MockRestServiceServer server;

    @Test
    @DisplayName("Successful GraphQL fetch returns parsed contests")
    void fetchContests_successful_returnsResponse() {
        String json = """
                {
                    "data": {
                        "topTwoContests": [
                            {
                                "title": "Weekly Contest 371",
                                "titleSlug": "weekly-contest-371",
                                "startTime": 1700000000,
                                "duration": 5400
                            },
                            {
                                "title": "Biweekly Contest 117",
                                "titleSlug": "biweekly-contest-117",
                                "startTime": 1700500000,
                                "duration": 5400
                            }
                        ]
                    }
                }
                """;

        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo("https://leetcode.com/graphql/"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        LeetCodeResponse response = leetCodeClient.fetchContests();

        assertThat(response.data()).isNotNull();
        assertThat(response.data().topTwoContests()).hasSize(2);
        assertThat(response.data().topTwoContests().get(0).title()).isEqualTo("Weekly Contest 371");
        assertThat(response.data().topTwoContests().get(0).titleSlug()).isEqualTo("weekly-contest-371");
        assertThat(response.data().topTwoContests().get(1).titleSlug()).isEqualTo("biweekly-contest-117");
    }

    @Test
    @DisplayName("GraphQL errors field in response throws LeetCodeApiException")
    void fetchContests_graphqlErrors_throwsException() {
        String json = """
                {
                    "data": null,
                    "errors": [
                        { "message": "Query not found" },
                        { "message": "Unauthorized access" }
                    ]
                }
                """;

        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo("https://leetcode.com/graphql/"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> leetCodeClient.fetchContests())
                .isInstanceOf(LeetCodeApiException.class)
                .hasMessageContaining("GraphQL errors")
                .hasMessageContaining("Query not found")
                .hasMessageContaining("Unauthorized access");
    }

    @Test
    @DisplayName("Null/Empty response body throws LeetCodeApiException")
    void fetchContests_nullResponse_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo("https://leetcode.com/graphql/"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> leetCodeClient.fetchContests())
                .isInstanceOf(LeetCodeApiException.class);
    }

    @Test
    @DisplayName("Server error (5xx) throws LeetCodeApiException")
    void fetchContests_serverError_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo("https://leetcode.com/graphql/"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        assertThatThrownBy(() -> leetCodeClient.fetchContests())
                .isInstanceOf(LeetCodeApiException.class);
    }

    @Test
    @DisplayName("HTTP 429 Too Many Requests throws LeetCodeApiException with rate-limit message")
    void fetchContests_http429_throwsRateLimitException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo("https://leetcode.com/graphql/"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> leetCodeClient.fetchContests())
                .isInstanceOf(com.cph.aggregation.exception.RateLimitException.class)
                .hasMessageContaining("rate limited")
                .hasMessageContaining("429");
    }
}
