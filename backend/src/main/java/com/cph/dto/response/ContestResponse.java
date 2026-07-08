package com.cph.dto.response;

import com.cph.enums.ContestStatus;
import com.cph.enums.Platform;

import java.time.LocalDateTime;

/**
 * Outbound DTO representing a single contest in API responses.
 *
 * <p>Constructed by the mapper from the {@code Contest} entity, ensuring
 * the persistence model is never serialized directly into the HTTP response.
 * Fields mirror the entity columns but are decoupled from JPA annotations.
 */
public final class ContestResponse {

    private final Long          id;
    private final String        title;
    private final Platform      platform;
    private final String        contestUrl;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final Integer       durationMinutes;
    private final ContestStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public ContestResponse(
            Long id,
            String title,
            Platform platform,
            String contestUrl,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Integer durationMinutes,
            ContestStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.id              = id;
        this.title           = title;
        this.platform        = platform;
        this.contestUrl      = contestUrl;
        this.startTime       = startTime;
        this.endTime         = endTime;
        this.durationMinutes = durationMinutes;
        this.status          = status;
        this.createdAt       = createdAt;
        this.updatedAt       = updatedAt;
    }

    // -------------------------------------------------------------------------
    // Accessors (immutable — no setters on response objects)
    // -------------------------------------------------------------------------

    public Long          getId()              { return id;              }
    public String        getTitle()           { return title;           }
    public Platform      getPlatform()        { return platform;        }
    public String        getContestUrl()      { return contestUrl;      }
    public LocalDateTime getStartTime()       { return startTime;       }
    public LocalDateTime getEndTime()         { return endTime;         }
    public Integer       getDurationMinutes() { return durationMinutes; }
    public ContestStatus getStatus()          { return status;          }
    public LocalDateTime getCreatedAt()       { return createdAt;       }
    public LocalDateTime getUpdatedAt()       { return updatedAt;       }
}
