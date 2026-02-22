package com.cleaningservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@Schema(description = "Availability response — adapts based on whether a time was requested")
public class AvailabilityResponse {

    @Schema(example = "2025-06-16")
    private LocalDate date;

    @Schema(description = "Provided start time (null for full-day queries)", example = "09:00")
    private LocalTime requestedStartTime;

    @Schema(description = "Requested duration in hours", example = "2")
    private Integer requestedDurationHours;

    @Schema(description = "Per-cleaner availability (for full-day queries)")
    private List<CleanerAvailabilityDto> cleanerAvailabilities;

    @Schema(description = "Vehicle group summaries (for slot queries with requiredCleaners > 1)")
    private List<VehicleGroupAvailabilityDto> vehicleGroups;

    @Schema(description = "Total number of available cleaners for the date/slot")
    private int totalAvailableCleaners;
}
