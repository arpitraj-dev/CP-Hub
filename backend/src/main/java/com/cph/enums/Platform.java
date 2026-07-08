package com.cph.enums;

/**
 * Represents the competitive programming platforms supported by the hub.
 *
 * <p>Stored as a STRING in the database (not ordinal) to ensure that adding,
 * removing, or reordering values never silently corrupts existing data.
 *
 * <p>To add a new platform: add the enum constant here and seed its contests.
 * No other structural changes are required.
 */
public enum Platform {

    LEETCODE,
    CODEFORCES,
    CODECHEF,
    ATCODER,
    HACKERRANK,
    HACKEREARTH
}
