package com.cph.aggregation.provider.hackerearth;

import com.cph.aggregation.provider.hackerearth.config.HackerEarthProperties;
import com.cph.aggregation.provider.hackerearth.dto.HackerEarthResponse;
import com.cph.aggregation.provider.hackerearth.exception.HackerEarthApiException;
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

@RestClientTest(components = {HackerEarthClient.class, HackerEarthProperties.class})
@ActiveProfiles("test")
class HackerEarthClientTest {

    private static final String EXPECTED_URL = "https://www.hackerearth.com/chrome-extension/events/";

    @Autowired
    private HackerEarthClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    @DisplayName("Successful fetch returns parsed contest lists")
    void fetchContests_successful_returnsResponse() {
        String json = """
                {
                    "response": [
                        {
                            "title": "Zerve Hackathon 2026",
                            "url": "https://www.hackerearth.com/challenges/hackathon/zerve-hackathon/",
                            "status": "ONGOING",
                            "start_utc_tz": "2026-06-08 16:30:00+00:00",
                            "end_utc_tz": "2026-09-13 18:29:00+00:00"
                        }
                    ]
                }
                """;

        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        HackerEarthResponse response = client.fetchContests();

        assertThat(response.response()).hasSize(1);
        assertThat(response.response().get(0).title()).isEqualTo("Zerve Hackathon 2026");
        assertThat(response.response().get(0).url()).isEqualTo("https://www.hackerearth.com/challenges/hackathon/zerve-hackathon/");
    }

    @Test
    @DisplayName("Null/Empty response body throws exception")
    void fetchContests_nullResponse_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.fetchContests())
                .isInstanceOf(HackerEarthApiException.class);
    }

    @Test
    @DisplayName("Server error (5xx) throws exception")
    void fetchContests_serverError_throwsException() {
        server.expect(org.springframework.test.web.client.ExpectedCount.max(3), requestTo(EXPECTED_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.fetchContests())
                .isInstanceOf(HackerEarthApiException.class);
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
