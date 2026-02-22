package com.cleaningservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@Schema(description = "Standard error response envelope")
public class ErrorResponse {

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "Short error code", example = "BOOKING_CONFLICT")
    private String error;

    @Schema(description = "Human-readable message", example = "Cleaner Alice Johnson is not available at the requested time")
    private String message;

    @Schema(description = "API path that produced the error", example = "/api/v1/bookings")
    private String path;

    @Schema(description = "Timestamp of the error")
    private LocalDateTime timestamp;

    @Schema(description = "Per-field validation errors (only on 400)")
    private Map<String, String> fieldErrors;
}
