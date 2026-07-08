package com.cph.aggregation.provider.hackerrank.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representation of a single contest entry returned by the HackerRank internal API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record HackerRankContest(
        @JsonProperty("id") Integer id,
        @JsonProperty("name") String name,
        @JsonProperty("slug") String slug,
        @JsonProperty("epoch_starttime") Long epochStarttime,
        @JsonProperty("epoch_endtime") Long epochEndtime
) {}
