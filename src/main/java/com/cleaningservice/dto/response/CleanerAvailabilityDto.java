package com.cleaningservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@Schema(description = "A cleaner's availability information for a given date")
public class CleanerAvailabilityDto {

    @Schema(example = "1")
    private Long cleanerId;

    @Schema(example = "Alice Johnson")
    private String cleanerName;

    @Schema(example = "1")
    private Long vehicleId;

    @Schema(example = "Vehicle Alpha")
    private String vehicleName;

    @Schema(description = "True if this cleaner is available for any slot on the requested date")
    private boolean available;

    @Schema(description = "List of 2-hour free slots this cleaner has (for full-day queries)")
    private List<TimeSlotDto> freeSlots;
}
