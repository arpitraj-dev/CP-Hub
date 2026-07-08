package com.cph.dto.request;

import com.cph.enums.ContestStatus;
import com.cph.enums.Platform;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

/**
 * Encapsulates all query parameters for the paginated contest list endpoint.
 *
 * <p>Binding query parameters into a dedicated object rather than individual
 * method arguments keeps the controller signature compact and makes it trivial
 * to add new filter dimensions (e.g., date range) without changing the method
 * signature.
 *
 * <p>All fields are optional; {@code null} values are interpreted by
 * {@code ContestSpecifications} as "no filter applied" for that dimension.
 */
public final class ContestFilterRequest {

    private Platform      platform;
    private ContestStatus status;
    private String        title;

    @Min(value = 0, message = "Page number must be zero or greater")
    private int page = 0;

    @Min(value = 1, message = "Page size must be at least 1")
    @Max(value = 100, message = "Page size must not exceed 100")
    private int size = 20;

    @Pattern(
        regexp = "^(title|platform|status|startTime|endTime|durationMinutes)$",
        message = "Sort field must be one of: title, platform, status, startTime, endTime, durationMinutes"
    )
    private String sortBy = "startTime";

    @Pattern(
        regexp = "^(asc|desc)$",
        message = "Sort direction must be 'asc' or 'desc'"
    )
    private String sortDir = "asc";

    // -------------------------------------------------------------------------
    // Accessors & Mutators (Spring MVC binds via setters)
    // -------------------------------------------------------------------------

    public Platform      getPlatform()  { return platform;  }
    public ContestStatus getStatus()    { return status;    }
    public String        getTitle()     { return title;     }
    public int           getPage()      { return page;      }
    public int           getSize()      { return size;      }
    public String        getSortBy()    { return sortBy;    }
    public String        getSortDir()   { return sortDir;   }

    public void setPlatform(Platform platform)       { this.platform = platform; }
    public void setStatus(ContestStatus status)      { this.status   = status;   }
    public void setTitle(String title)               { this.title    = title;    }
    public void setPage(int page)                    { this.page     = page;     }
    public void setSize(int size)                    { this.size     = size;     }
    public void setSortBy(String sortBy)             { this.sortBy   = sortBy;   }
    public void setSortDir(String sortDir)           { this.sortDir  = sortDir;  }
}
