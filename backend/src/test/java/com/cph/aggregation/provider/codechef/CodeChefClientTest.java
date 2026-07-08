package com.cph.aggregation.provider.codechef;

import com.cph.aggregation.provider.codechef.config.CodeChefProperties;
import com.cph.aggregation.provider.codechef.dto.CodeChefResponse;
import com.cph.aggregation.provider.codechef.exception.CodeChefApiException;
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
 * Unit tests for {@link CodeChefClient} using a Mock Rest Service Server.
 */
@RestClientTest(components = {CodeChefClient.class, CodeChefProperties.class})
@ActiveProfiles("test")
class CodeChefClientTest {

    private static final String EXPECTED_URL =
            "https://www.codechef.com/api/list/contests/all?sort_by=START&sorting_order=asc&offset=0&mode=all";

    @Autowired
    private CodeChefClient codeChefClient;

    @Autowired
    private MockRestServiceServer server;

    @Test
    @DisplayName("Successful fetch returns parsed contest lists")
    void fetchContests_successful_returnsResponse() {
        String json = """
                {
                    "status": "success",
                    "message": "All contests list",
                    "present_contests": [],
                    "future_contests": [
                        {
                            "contest_code": "START246",
                            "contest_name": "Starters 246",
                            "contest_start_date_iso": "2026-07-08T20:00:00+05:30",
                            "contest_end_date_iso": "2026-07-08T22:00:00+05:30",
                            "contest_duration": "120",
                            "distinct_users": 0
                        }
                    ]
                }
                """;

        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        CodeChefResponse response = codeChefClient.fetchContests();

        assertThat(response.status()).isEqualTo("success");
        assertThat(response.presentContests()).isEmpty();
        assertThat(response.futureContests()).hasSize(1);
        assertThat(response.futureContests().get(0).contestCode()).isEqualTo("START246");
        assertThat(response.futureContests().get(0).contestName()).isEqualTo("Starters 246");
    }

    @Test
    @DisplayName("Non-success status throws CodeChefApiException")
    void fetchContests_nonSuccessStatus_throwsException() {
        String json = """
                {
                    "status": "error",
                    "message": "Something went wrong"
                }
                """;

        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> codeChefClient.fetchContests())
                .isInstanceOf(CodeChefApiException.class)
                .hasMessageContaining("error");
    }

    @Test
    @DisplayName("Null/Empty response body throws CodeChefApiException")
    void fetchContests_nullResponse_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> codeChefClient.fetchContests())
                .isInstanceOf(CodeChefApiException.class);
    }

    @Test
    @DisplayName("Server error (5xx) throws CodeChefApiException")
    void fetchContests_serverError_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThatThrownBy(() -> codeChefClient.fetchContests())
                .isInstanceOf(CodeChefApiException.class);
    }

    @Test
    @DisplayName("HTTP 429 Too Many Requests throws CodeChefApiException with rate-limit message")
    void fetchContests_http429_throwsRateLimitException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> codeChefClient.fetchContests())
                .isInstanceOf(com.cph.aggregation.exception.RateLimitException.class)
                .hasMessageContaining("rate limited")
                .hasMessageContaining("429");
    }
}
