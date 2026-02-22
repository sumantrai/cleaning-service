package com.cleaningservice.controller;

import com.cleaningservice.dto.request.AvailabilityRequest;
import com.cleaningservice.dto.response.AvailabilityResponse;
import com.cleaningservice.service.AvailabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * REST controller for availability queries.
 *
 * Two endpoints:
 *  GET /api/v1/availability?date=       → full-day per-cleaner slots
 *  GET /api/v1/availability/slot?...    → specific slot with vehicle grouping
 */
@RestController
@RequestMapping("/api/v1/availability")
@RequiredArgsConstructor
@Validated
@Tag(name = "Availability", description = "Check cleaner availability by date or specific time slot")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @Operation(
        summary = "Check availability for a date",
        description = "Returns all active cleaners with their free time slots for the given date. " +
                      "Fridays return empty availability. All times in 08:00–22:00."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Availability data returned",
            content = @Content(schema = @Schema(implementation = AvailabilityResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid date parameter")
    })
    @GetMapping
    public ResponseEntity<AvailabilityResponse> getDateAvailability(
            @Parameter(description = "Date to check (yyyy-MM-dd)", example = "2025-06-16", required = true)
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        AvailabilityRequest request = new AvailabilityRequest();
        request.setDate(date);
        return ResponseEntity.ok(availabilityService.checkAvailability(request));
    }

    @Operation(
        summary = "Check availability for a specific time slot",
        description = "Returns cleaners available for the entire requested window, " +
                      "grouped by vehicle. Enforces 30-minute break rule."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Slot availability returned"),
        @ApiResponse(responseCode = "400", description = "Invalid parameters (e.g. Friday, outside hours, bad duration)")
    })
    @GetMapping("/slot")
    public ResponseEntity<AvailabilityResponse> getSlotAvailability(
            @Parameter(description = "Date", example = "2025-06-16", required = true)
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,

            @Parameter(description = "Start time (HH:mm)", example = "09:00", required = true)
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,

            @Parameter(description = "Duration in hours — must be 2 or 4", example = "2", required = true)
            @RequestParam @NotNull Integer durationHours,

            @Parameter(description = "Number of cleaners needed (1–3), used to filter eligible vehicle groups",
                       example = "2")
            @RequestParam(required = false) Integer requiredCleaners) {

        AvailabilityRequest request = new AvailabilityRequest();
        request.setDate(date);
        request.setStartTime(startTime);
        request.setDurationHours(durationHours);
        request.setRequiredCleaners(requiredCleaners);

        return ResponseEntity.ok(availabilityService.checkAvailability(request));
    }
}
