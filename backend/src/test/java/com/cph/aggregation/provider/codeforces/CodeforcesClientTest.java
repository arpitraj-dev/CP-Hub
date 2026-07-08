package com.cph.aggregation.provider.codeforces;

import com.cph.aggregation.provider.codeforces.config.CodeforcesProperties;
import com.cph.aggregation.provider.codeforces.dto.CodeforcesResponse;
import com.cph.aggregation.provider.codeforces.exception.CodeforcesApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Unit tests for {@link CodeforcesClient} using a Mock Rest Service Server.
 */
@RestClientTest(components = {CodeforcesClient.class, CodeforcesProperties.class})
@ActiveProfiles("test")
class CodeforcesClientTest {

    @Autowired
    private CodeforcesClient codeforcesClient;

    @Autowired
    private MockRestServiceServer server;

    @Test
    @DisplayName("Successful fetch returns OK response with contests")
    void fetchContests_successful_returnsResponse() {
        String json = """
                {
                    "status": "OK",
                    "result": [
                        {
                            "id": 566,
                            "name": "Codeforces Round #317",
                            "type": "CF",
                            "phase": "FINISHED",
                            "frozen": false,
                            "durationSeconds": 7200,
                            "startTimeSeconds": 1440268500,
                            "relativeTimeSeconds": 29885
                        }
                    ]
                }
                """;

        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo("https://codeforces.com/api/contest.list"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        CodeforcesResponse response = codeforcesClient.fetchContests();

        assertThat(response.status()).isEqualTo("OK");
        assertThat(response.result()).hasSize(1);
        assertThat(response.result().get(0).id()).isEqualTo(566);
        assertThat(response.result().get(0).name()).isEqualTo("Codeforces Round #317");
    }

    @Test
    @DisplayName("Api returning non-OK status throws CodeforcesApiException")
    void fetchContests_statusNotOk_throwsException() {
        String json = """
                {
                    "status": "FAILED",
                    "comment": "Limit exceeded"
                }
                """;

        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo("https://codeforces.com/api/contest.list"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> codeforcesClient.fetchContests())
                .isInstanceOf(CodeforcesApiException.class)
                .hasMessageContaining("FAILED")
                .hasMessageContaining("Limit exceeded");
    }

    @Test
    @DisplayName("Null/Empty response throws CodeforcesApiException")
    void fetchContests_nullResponse_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo("https://codeforces.com/api/contest.list"))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> codeforcesClient.fetchContests())
                .isInstanceOf(CodeforcesApiException.class);
    }

    @Test
    @DisplayName("ServerError response throws CodeforcesApiException")
    void fetchContests_serverError_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo("https://codeforces.com/api/contest.list"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> codeforcesClient.fetchContests())
                .isInstanceOf(CodeforcesApiException.class);
    }
}
