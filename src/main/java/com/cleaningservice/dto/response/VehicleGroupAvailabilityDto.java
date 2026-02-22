package com.cleaningservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@Schema(description = "Availability of a vehicle's cleaner team for a specific time slot")
public class VehicleGroupAvailabilityDto {

    private Long vehicleId;
    private String vehicleName;

    @Schema(description = "Cleaners from this vehicle who are available for the requested slot")
    private List<CleanerAvailabilityDto> availableCleaners;

    @Schema(description = "True if this vehicle has enough cleaners for the requested count")
    private boolean canFulfillRequest;
}
