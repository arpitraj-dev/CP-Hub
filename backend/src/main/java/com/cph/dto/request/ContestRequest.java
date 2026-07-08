package com.cph.dto.request;

import com.cph.enums.ContestStatus;
import com.cph.enums.Platform;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

/**
 * Inbound DTO for contest creation and update operations.
 *
 * <p>Jakarta Bean Validation annotations are placed here rather than on the
 * entity, keeping the persistence model free of web-layer concerns.
 * The service layer receives a validated instance; the entity never reaches
 * the controller.
 */
public final class ContestRequest {

    @NotBlank(message = "Title must not be blank")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @NotNull(message = "Platform must not be null")
    private Platform platform;

    @NotBlank(message = "Contest URL must not be blank")
    @URL(message = "Contest URL must be a valid URL")
    @Size(max = 500, message = "Contest URL must not exceed 500 characters")
    private String contestUrl;

    @NotNull(message = "Start time must not be null")
    private LocalDateTime startTime;

    @NotNull(message = "End time must not be null")
    private LocalDateTime endTime;

    @NotNull(message = "Duration must not be null")
    @Positive(message = "Duration must be a positive number of minutes")
    private Integer durationMinutes;

    @NotNull(message = "Status must not be null")
    private ContestStatus status;

    // -------------------------------------------------------------------------
    // Accessors & Mutators (required for Jackson deserialization)
    // -------------------------------------------------------------------------

    public String         getTitle()           { return title;           }
    public Platform       getPlatform()         { return platform;        }
    public String         getContestUrl()       { return contestUrl;      }
    public LocalDateTime  getStartTime()        { return startTime;       }
    public LocalDateTime  getEndTime()          { return endTime;         }
    public Integer        getDurationMinutes()  { return durationMinutes; }
    public ContestStatus  getStatus()           { return status;          }

    public void setTitle(String title)                       { this.title           = title;           }
    public void setPlatform(Platform platform)               { this.platform        = platform;        }
    public void setContestUrl(String contestUrl)             { this.contestUrl      = contestUrl;      }
    public void setStartTime(LocalDateTime startTime)        { this.startTime       = startTime;       }
    public void setEndTime(LocalDateTime endTime)            { this.endTime         = endTime;         }
    public void setDurationMinutes(Integer durationMinutes)  { this.durationMinutes = durationMinutes; }
    public void setStatus(ContestStatus status)              { this.status          = status;          }
}
