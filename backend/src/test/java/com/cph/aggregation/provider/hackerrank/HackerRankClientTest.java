package com.cph.aggregation.provider.hackerrank;

import com.cph.aggregation.provider.hackerrank.config.HackerRankProperties;
import com.cph.aggregation.provider.hackerrank.dto.HackerRankResponse;
import com.cph.aggregation.provider.hackerrank.exception.HackerRankApiException;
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
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@RestClientTest(components = {HackerRankClient.class, HackerRankProperties.class})
@ActiveProfiles("test")
class HackerRankClientTest {

    private static final String EXPECTED_URL = "https://www.hackerrank.com/rest/contests/upcoming";

    @Autowired
    private HackerRankClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    @DisplayName("Successful fetch returns parsed contest lists")
    void fetchContests_successful_returnsResponse() {
        String json = """
                {
                    "models": [
                        {
                            "id": 388008,
                            "name": "HackerRank Orchestrate August'26",
                            "slug": "hackerrank-orchestrate-august26",
                            "epoch_starttime": 1785587400,
                            "epoch_endtime": 1785673800
                        }
                    ]
                }
                """;

        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        HackerRankResponse response = client.fetchContests();

        assertThat(response.models()).hasSize(1);
        assertThat(response.models().get(0).id()).isEqualTo(388008);
        assertThat(response.models().get(0).name()).isEqualTo("HackerRank Orchestrate August'26");
    }

    @Test
    @DisplayName("Null/Empty response body throws exception")
    void fetchContests_nullResponse_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.fetchContests())
                .isInstanceOf(HackerRankApiException.class);
    }

    @Test
    @DisplayName("Server error (5xx) throws exception")
    void fetchContests_serverError_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.fetchContests())
                .isInstanceOf(HackerRankApiException.class);
    }

    @Test
    @DisplayName("HTTP 429 Too Many Requests throws Rate Limit Exception")
    void fetchContests_http429_throwsRateLimitException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> client.fetchContests())
                .isInstanceOf(com.cph.aggregation.exception.RateLimitException.class)
                .hasMessageContaining("rate limited");
    }
}
