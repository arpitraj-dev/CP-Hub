package com.cph.aggregation.provider.hackerrank.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Root wrapper for the HackerRank contest list API response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record HackerRankResponse(
        @JsonProperty("models") List<HackerRankContest> models
) {}
