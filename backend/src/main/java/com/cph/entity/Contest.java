package com.cph.entity;

import com.cph.enums.ContestStatus;
import com.cph.enums.Platform;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Persistence model for a competitive programming contest.
 *
 * <p><b>ID Strategy:</b> {@code IDENTITY} (BIGSERIAL in PostgreSQL) is used over UUID
 * because contests are public data (guessability is not a concern) and sequential
 * Long IDs produce smaller, more cache-friendly B-tree indexes. UUID can be
 * introduced as an additional opaque external identifier if needed later without
 * a migration of the primary key.
 *
 * <p><b>Enum storage:</b> Both {@link Platform} and {@link ContestStatus} are stored
 * as {@link EnumType#STRING} to protect against silent data corruption if enum
 * ordering changes in the future.
 *
 * <p><b>Auditing:</b> {@code createdAt} and {@code updatedAt} are managed automatically
 * by Spring Data JPA Auditing. The {@link AuditingEntityListener} must be enabled via
 * {@code @EnableJpaAuditing} on a configuration class.
 *
 * <p><b>Indexes (defined at DB level via schema migration, documented here):</b>
 * <ul>
 *   <li>{@code idx_contests_platform} — supports filtering by platform</li>
 *   <li>{@code idx_contests_status} — supports filtering by status</li>
 *   <li>{@code idx_contests_platform_status} — composite, for combined filters (most common)</li>
 *   <li>{@code idx_contests_start_time} — supports sorting by start time (descending)</li>
 *   <li>{@code idx_contests_platform_provider_id} — composite, for external provider upserts</li>
 * </ul>
 */
@Entity
@Table(
    name = "contests",
    indexes = {
        @Index(name = "idx_contests_platform",        columnList = "platform"),
        @Index(name = "idx_contests_status",          columnList = "status"),
        @Index(name = "idx_contests_platform_status", columnList = "platform, status"),
        @Index(name = "idx_contests_start_time",      columnList = "start_time"),
        @Index(name = "idx_contests_platform_provider_id", columnList = "platform, provider_contest_id")
    }
)
@EntityListeners(AuditingEntityListener.class)
public class Contest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Platform platform;

    @Column(name = "contest_url", nullable = false, length = 500)
    private String contestUrl;

    /**
     * Platform-specific identifier for this contest (e.g., Codeforces contest ID).
     * Nullable — not all providers expose a stable identifier.
     * Used together with {@link #platform} for upsert lookups when available.
     */
    @Column(name = "provider_contest_id", length = 100)
    private String providerContestId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    /**
     * Stored explicitly for query convenience and future caching.
     * Derivable from {@code endTime - startTime}, but pre-computing avoids
     * repeated calculation in every response and is useful for aggregations.
     */
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContestStatus status;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    protected Contest() {
        // Required by JPA
    }

    private Contest(Builder builder) {
        this.title             = builder.title;
        this.platform          = builder.platform;
        this.contestUrl        = builder.contestUrl;
        this.providerContestId = builder.providerContestId;
        this.startTime         = builder.startTime;
        this.endTime           = builder.endTime;
        this.durationMinutes   = builder.durationMinutes;
        this.status            = builder.status;
    }

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------

    /**
     * Fluent builder for constructing {@link Contest} instances.
     *
     * <p>Used instead of an all-args constructor to keep object construction
     * readable as the number of fields grows, and to make test data construction
     * self-documenting.
     */
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private String title;
        private Platform platform;
        private String contestUrl;
        private String providerContestId;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer durationMinutes;
        private ContestStatus status;

        private Builder() {}

        public Builder title(String title)                       { this.title           = title;           return this; }
        public Builder platform(Platform platform)               { this.platform        = platform;        return this; }
        public Builder contestUrl(String contestUrl)                     { this.contestUrl        = contestUrl;        return this; }
        public Builder providerContestId(String providerContestId)       { this.providerContestId = providerContestId; return this; }
        public Builder startTime(LocalDateTime startTime)        { this.startTime       = startTime;       return this; }
        public Builder endTime(LocalDateTime endTime)            { this.endTime         = endTime;         return this; }
        public Builder durationMinutes(Integer durationMinutes)  { this.durationMinutes = durationMinutes; return this; }
        public Builder status(ContestStatus status)              { this.status          = status;          return this; }

        public Contest build() {
            return new Contest(this);
        }
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public Long getId()                    { return id; }
    public String getTitle()               { return title; }
    public Platform getPlatform()          { return platform; }
    public String getContestUrl()          { return contestUrl; }
    public String getProviderContestId()   { return providerContestId; }
    public LocalDateTime getStartTime()    { return startTime; }
    public LocalDateTime getEndTime()      { return endTime; }
    public Integer getDurationMinutes()    { return durationMinutes; }
    public ContestStatus getStatus()       { return status; }
    public LocalDateTime getCreatedAt()    { return createdAt; }
    public LocalDateTime getUpdatedAt()    { return updatedAt; }

    // -------------------------------------------------------------------------
    // Mutators (only fields that have legitimate business reasons to change)
    // -------------------------------------------------------------------------

    public void setTitle(String title)                       { this.title           = title; }
    public void setPlatform(Platform platform)               { this.platform        = platform; }
    public void setContestUrl(String contestUrl)                     { this.contestUrl        = contestUrl; }
    public void setProviderContestId(String providerContestId)       { this.providerContestId = providerContestId; }
    public void setStartTime(LocalDateTime startTime)                { this.startTime         = startTime; }
    public void setEndTime(LocalDateTime endTime)            { this.endTime         = endTime; }
    public void setDurationMinutes(Integer durationMinutes)  { this.durationMinutes = durationMinutes; }
    public void setStatus(ContestStatus status)              { this.status          = status; }
}
