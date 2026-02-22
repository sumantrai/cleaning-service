package com.cleaningservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Request body for updating an existing booking")
public class BookingUpdateRequest {

    @NotNull(message = "startDateTime is required")
    @Future(message = "New booking time must be in the future")
    @Schema(description = "New start time for the booking", example = "2025-06-17T10:00:00")
    private LocalDateTime startDateTime;

    @NotNull(message = "durationHours is required")
    @Schema(description = "Duration in hours — must be 2 or 4", example = "4")
    private Integer durationHours;

    @NotNull(message = "requiredCleaners is required")
    @Min(value = 1) @Max(value = 3)
    @Schema(description = "Number of cleaners needed (1–3)", example = "2")
    private Integer requiredCleaners;

    @Schema(example = "New address if changed")
    private String address;

    @Schema(example = "Updated instructions")
    private String notes;
}
