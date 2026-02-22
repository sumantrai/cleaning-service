package com.cleaningservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Schema(description = "Query parameters for availability check")
public class AvailabilityRequest {

    @NotNull
    @Schema(description = "Date to check availability for", example = "2025-06-16")
    private LocalDate date;

    @Schema(description = "Optional: specific start time to check", example = "09:00")
    private LocalTime startTime;

    @Schema(description = "Optional: duration in hours (required if startTime is provided)",
            example = "2", allowableValues = {"2", "4"})
    private Integer durationHours;

    @Schema(description = "Number of cleaners needed (1–3, used to filter same-vehicle groups)")
    private Integer requiredCleaners;
}
