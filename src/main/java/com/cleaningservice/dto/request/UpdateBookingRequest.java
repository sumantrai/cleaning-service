package com.cleaningservice.dto.request;

import com.cleaningservice.validation.ValidDuration;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Request body for updating an existing booking.
 * All fields are optional – only non-null fields are applied.
 * This gives a PATCH-like semantic even on a PUT endpoint,
 * keeping the API simple while maintaining flexibility.
 */
@Data
@Schema(description = "Request payload for updating an existing booking")
public class UpdateBookingRequest {

    @Future(message = "Booking must be in the future")
    @Schema(
        description = "New start date and time",
        example = "2025-03-12T10:00:00"
    )
    private LocalDateTime startDateTime;

    @ValidDuration(allowNull = true)
    @Schema(
        description = "New duration – 2 or 4 hours",
        example = "4",
        allowableValues = {"2", "4"}
    )
    private Integer durationHours;

    @Min(value = 1, message = "At least 1 cleaner required")
    @Max(value = 3, message = "Maximum 3 cleaners allowed")
    @Schema(description = "New number of cleaners", example = "3")
    private Integer requiredCleaners;

    @Size(max = 150)
    @Schema(description = "Updated customer name")
    private String customerName;

    @Email
    @Size(max = 150)
    @Schema(description = "Updated customer email")
    private String customerEmail;

    @Size(max = 1000)
    @Schema(description = "Updated notes")
    private String notes;
}
