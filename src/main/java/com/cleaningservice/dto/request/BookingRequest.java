package com.cleaningservice.dto.request;

import com.cleaningservice.validation.ValidDuration;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Request body for creating a new booking.
 *
 * Validation layers:
 * 1. Bean Validation – field-level constraints checked before the service is called.
 * 2. Service layer   – business rule checks (Friday, hours, break, same-vehicle).
 */
@Data
@Schema(description = "Request payload for creating a new cleaning booking")
public class BookingRequest {

    @NotNull(message = "startDateTime is required")
    @Future(message = "Booking must be in the future")
    @Schema(
        description = "Start date and time of the booking",
        example = "2025-03-10T09:00:00",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LocalDateTime startDateTime;

    @NotNull(message = "durationHours is required")
    @ValidDuration
    @Schema(
        description = "Duration in hours – must be 2 or 4",
        example = "2",
        allowableValues = {"2", "4"},
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer durationHours;

    @NotNull(message = "requiredCleaners is required")
    @Min(value = 1, message = "At least 1 cleaner required")
    @Max(value = 3, message = "Maximum 3 cleaners allowed")
    @Schema(
        description = "Number of cleaners needed",
        example = "2",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer requiredCleaners;

    @Size(max = 150)
    @Schema(description = "Customer full name", example = "Jane Smith")
    private String customerName;

    @Email
    @Size(max = 150)
    @Schema(description = "Customer email address", example = "jane@example.com")
    private String customerEmail;

    @Size(max = 1000)
    @Schema(description = "Optional notes for the cleaning team", example = "Please focus on kitchen and bathrooms")
    private String notes;
}
