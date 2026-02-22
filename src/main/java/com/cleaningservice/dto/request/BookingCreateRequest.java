package com.cleaningservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Request body for creating a new cleaning booking")
public class BookingCreateRequest {

    @NotNull(message = "startDateTime is required")
    @Future(message = "Booking must be in the future")
    @Schema(description = "Booking start time (must be Mon–Thu or Sat–Sun, 08:00–22:00, not Friday)",
            example = "2025-06-16T09:00:00")
    private LocalDateTime startDateTime;

    @NotNull(message = "durationHours is required")
    @Schema(description = "Duration in hours — must be 2 or 4", example = "2", allowableValues = {"2", "4"})
    private Integer durationHours;

    @NotNull(message = "requiredCleaners is required")
    @Min(value = 1, message = "At least 1 cleaner required")
    @Max(value = 3, message = "Maximum 3 cleaners allowed")
    @Schema(description = "Number of cleaners needed (1–3)", example = "2")
    private Integer requiredCleaners;

    @NotBlank(message = "customerName is required")
    @Size(max = 200)
    @Schema(example = "Jane Smith")
    private String customerName;

    @NotBlank(message = "customerEmail is required")
    @Email(message = "Must be a valid email address")
    @Schema(example = "jane@example.com")
    private String customerEmail;

    @Schema(example = "+1-555-9876")
    private String customerPhone;

    @NotBlank(message = "address is required")
    @Schema(example = "123 Oak Street, Springfield, IL 62701")
    private String address;

    @Schema(example = "Please bring eco-friendly products")
    private String notes;
}
