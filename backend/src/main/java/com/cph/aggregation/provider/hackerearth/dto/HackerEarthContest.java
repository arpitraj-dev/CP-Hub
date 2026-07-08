package com.cph.aggregation.provider.hackerearth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representation of a single event/contest entry returned by the HackerEarth internal API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record HackerEarthContest(
        @JsonProperty("title") String title,
        @JsonProperty("url") String url,
        @JsonProperty("status") String status,
        @JsonProperty("start_utc_tz") String startUtcTz,
        @JsonProperty("end_utc_tz") String endUtcTz,
        @JsonProperty("challenge_type") String challengeType
) {}
