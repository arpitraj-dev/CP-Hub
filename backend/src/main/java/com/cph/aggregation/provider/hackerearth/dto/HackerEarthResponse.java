package com.cph.aggregation.provider.hackerearth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Root wrapper for the HackerEarth events list API response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record HackerEarthResponse(
        @JsonProperty("response") List<HackerEarthContest> response
) {}
