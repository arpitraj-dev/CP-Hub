package com.cph.specification;

import com.cph.entity.Contest;
import com.cph.enums.ContestStatus;
import com.cph.enums.Platform;
import org.springframework.data.jpa.domain.Specification;

/**
 * Composable JPA {@link Specification} factory for {@link Contest} queries.
 *
 * <p>Each static method returns an independent, testable predicate.
 * The service layer composes them with {@code Specification.where(...).and(...)}
 * at runtime, so only the predicates whose filters are non-null are applied.
 *
 * <p><b>Why Specifications?</b> The contest list endpoint accepts multiple
 * optional filters (platform, status). Writing a repository method for every
 * combination produces a combinatorial explosion. The Specification pattern
 * decouples each filter into an isolated predicate that can be freely combined.
 *
 * <p><b>Future extensions:</b> add methods like {@code startTimeAfter(LocalDateTime)}
 * or {@code titleContains(String)} without touching existing code.
 */
public final class ContestSpecifications {

    private ContestSpecifications() {
        // Static factory — not instantiable
    }

    /**
     * Filters contests by the given platform.
     *
     * @param platform the platform to match, or {@code null} for no filter
     * @return a specification that restricts by platform, or a no-op if null
     */
    public static Specification<Contest> hasPlatform(Platform platform) {
        return (root, query, cb) ->
                platform == null ? cb.conjunction() : cb.equal(root.get("platform"), platform);
    }

    /**
     * Filters contests by the given lifecycle status.
     *
     * @param status the status to match, or {@code null} for no filter
     * @return a specification that restricts by status, or a no-op if null
     */
    public static Specification<Contest> hasStatus(ContestStatus status) {
        return (root, query, cb) ->
                status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    /**
     * Filters contests by title (case-insensitive substring match).
     */
    public static Specification<Contest> hasTitle(String title) {
        return (root, query, cb) ->
                (title == null || title.isBlank()) ? cb.conjunction() : cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
    }
}
