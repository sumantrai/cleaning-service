package com.cleaningservice.controller;

import com.cleaningservice.dto.request.BookingCreateRequest;
import com.cleaningservice.dto.request.BookingUpdateRequest;
import com.cleaningservice.dto.response.BookingResponse;
import com.cleaningservice.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for booking CRUD operations.
 *
 * POST /api/v1/bookings       → create
 * GET  /api/v1/bookings/{id}  → read
 * PUT  /api/v1/bookings/{id}  → update (reschedule + reassign cleaners)
 * DELETE /api/v1/bookings/{id}→ cancel (soft-delete via status)
 */
@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Create, retrieve, update, and cancel cleaning bookings")
public class BookingController {

    private final BookingService bookingService;

    @Operation(
        summary = "Create a new booking",
        description = """
            Creates a new cleaning appointment. The system automatically selects
            the optimal cleaner group from the same vehicle. Validates:
            - No Friday bookings
            - Duration is 2 or 4 hours only
            - Working hours 08:00–22:00
            - 30-minute break between consecutive bookings
            - If >1 cleaner: all from same vehicle
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Booking created successfully",
            content = @Content(schema = @Schema(implementation = BookingResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation error or business rule violation"),
        @ApiResponse(responseCode = "409", description = "Booking conflict"),
        @ApiResponse(responseCode = "422", description = "No available cleaners for the slot")
    })
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    @Operation(summary = "Get booking by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Booking found"),
        @ApiResponse(responseCode = "404", description = "Booking not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBooking(
            @Parameter(description = "Booking ID", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBooking(id));
    }

    @Operation(
        summary = "Update / reschedule a booking",
        description = """
            Reschedules an existing booking to a new date/time. The system
            automatically re-evaluates and reassigns cleaners based on the new slot.
            Cancelled bookings cannot be updated.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Booking updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid update or business rule violation"),
        @ApiResponse(responseCode = "404", description = "Booking not found"),
        @ApiResponse(responseCode = "422", description = "No available cleaners for the new slot")
    })
    @PutMapping("/{id}")
    public ResponseEntity<BookingResponse> updateBooking(
            @Parameter(description = "Booking ID") @PathVariable Long id,
            @Valid @RequestBody BookingUpdateRequest request) {
        return ResponseEntity.ok(bookingService.updateBooking(id, request));
    }

    @Operation(
        summary = "Cancel a booking",
        description = "Soft-deletes a booking by setting status to CANCELLED. " +
                      "The slot becomes available for new bookings immediately."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Booking cancelled"),
        @ApiResponse(responseCode = "400", description = "Booking already cancelled"),
        @ApiResponse(responseCode = "404", description = "Booking not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<BookingResponse> cancelBooking(
            @Parameter(description = "Booking ID") @PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelBooking(id));
    }
}
