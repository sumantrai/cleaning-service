package com.cleaningservice.mapper;

import com.cleaningservice.domain.entity.Booking;
import com.cleaningservice.domain.entity.BookingCleaner;
import com.cleaningservice.dto.response.BookingResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Manual mapper (no MapStruct needed here since the mapping is non-trivial).
 * Kept deliberately simple – maps only what the API needs to expose,
 * preventing over-exposure of internal domain state.
 */
@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {

        List<BookingResponse.CleanerSummary> cleaners =
                booking.getBookingCleaners().stream()
                        .map(BookingCleaner::getCleaner)
                        .map(c -> BookingResponse.CleanerSummary.builder()
                                .cleanerId(c.getId())
                                .name(c.getName())
                                .email(c.getEmail())
                                .build())
                        .toList();

        BookingResponse.VehicleSummary vehicleSummary =
                booking.getVehicle() != null
                        ? BookingResponse.VehicleSummary.builder()
                        .vehicleId(booking.getVehicle().getId())
                        .plate(booking.getVehicle().getLicensePlate())
                        .build()
                        : null;

        return BookingResponse.builder()
                .id(booking.getId())
                .startDateTime(booking.getStartDateTime())
                .endDateTime(booking.getEndDateTime())
                .durationHours(booking.getDurationHours())
                .requiredCleaners(booking.getRequiredCleaners())
                .vehicle(vehicleSummary)
                .assignedCleaners(cleaners)
                .status(booking.getStatus())
                .customerName(booking.getCustomerName())
                .customerEmail(booking.getCustomerEmail())
                .notes(booking.getNotes())
                .version(booking.getVersion())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}
