package com.cph.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/**
 * Generic envelope returned by every API endpoint in this application.
 *
 * <p>Using a typed wrapper ensures clients always parse the same JSON shape,
 * regardless of whether the operation succeeded or failed. The {@code data}
 * field is omitted from the JSON output when {@code null} (e.g., on errors),
 * keeping error payloads clean.
 *
 * @param <T> the type of the response payload
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ApiResponse<T> {

    private final boolean success;
    private final String  message;
    private final T       data;
    private final Instant timestamp;

    private ApiResponse(boolean success, String message, T data) {
        this.success   = success;
        this.message   = message;
        this.data      = data;
        this.timestamp = Instant.now();
    }

    // -------------------------------------------------------------------------
    // Factory methods
    // -------------------------------------------------------------------------

    /** Creates a success response carrying a payload. */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /** Creates a success response with no payload (e.g., DELETE operations). */
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null);
    }

    /** Creates an error response with no payload. */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public boolean isSuccess()   { return success;   }
    public String  getMessage()  { return message;   }
    public T       getData()     { return data;      }
    public Instant getTimestamp(){ return timestamp; }
}
