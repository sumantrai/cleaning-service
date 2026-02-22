package com.cleaningservice.service;

import com.cleaningservice.domain.entity.*;
import com.cleaningservice.domain.enums.*;
import com.cleaningservice.dto.request.*;
import com.cleaningservice.dto.response.BookingResponse;
import com.cleaningservice.exception.*;
import com.cleaningservice.repository.BookingRepository;
import com.cleaningservice.util.BookingTimeValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CleanerSelectionService cleanerSelectionService;

    // CREATE Booking
    @Transactional
    public BookingResponse createBooking(BookingCreateRequest request) {

        BookingDuration.fromHours(request.getDurationHours());
        BookingTimeValidator.validateBookingTime(
                request.getStartDateTime(),
                request.getDurationHours()
        );

        LocalDateTime start = request.getStartDateTime();
        LocalDateTime end = start.plusHours(request.getDurationHours());

        List<Cleaner> cleaners =
                cleanerSelectionService.findAvailableCleanerGroup(
                        start, end, request.getRequiredCleaners(), null
                );

        Booking booking = Booking.builder()
                .startDateTime(start)
                .durationHours(request.getDurationHours())
                .endDateTime(end)
                .requiredCleaners(request.getRequiredCleaners())
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .customerPhone(request.getCustomerPhone())
                .address(request.getAddress())
                .notes(request.getNotes())
                .vehicle(cleaners.get(0).getVehicle())
                .build();

        cleaners.forEach(c ->
                booking.addBookingCleaner(
                        BookingCleaner.builder()
                                .booking(booking)
                                .cleaner(c)
                                .build()
                )
        );

        Booking saved = bookingRepository.save(booking);
        return toResponse(saved, cleaners);
    }

    // UPDATE Booking
    @Transactional
    public BookingResponse updateBooking(Long bookingId, BookingUpdateRequest request) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED)
            throw new InvalidBookingException("Cannot update cancelled booking");

        BookingDuration.fromHours(request.getDurationHours());
        BookingTimeValidator.validateBookingTime(
                request.getStartDateTime(),
                request.getDurationHours()
        );

        LocalDateTime newStart = request.getStartDateTime();
        LocalDateTime newEnd = newStart.plusHours(request.getDurationHours());

        List<Cleaner> newCleaners =
                cleanerSelectionService.findAvailableCleanerGroup(
                        newStart, newEnd, request.getRequiredCleaners(), bookingId
                );

        // Domain Updates
        booking.updateSchedule(newStart, request.getDurationHours());

        booking.updateDetails(
                request.getRequiredCleaners(),
                request.getAddress(),
                request.getNotes(),
                newCleaners.get(0).getVehicle()
        );

        // FIX: Clear existing cleaners and flush the DELETEs to the DB immediately.
        // Without the flush, Hibernate batches the DELETEs and INSERTs together,
        // causing a unique constraint violation on (booking_id, cleaner_id)
        // when any cleaner from the new list already exists on this booking.
        booking.clearBookingCleaners();
        bookingRepository.saveAndFlush(booking); // <-- forces DELETE SQL before INSERT

        newCleaners.forEach(c ->
                booking.addBookingCleaner(
                        BookingCleaner.builder()
                                .booking(booking)
                                .cleaner(c)
                                .build()
                )
        );

        Booking updated = bookingRepository.save(booking);
        return toResponse(updated, newCleaners);
    }

    // CANCEL Booking
    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        booking.cancel();

        List<Cleaner> cleaners = booking.getBookingCleaners()
                .stream()
                .map(BookingCleaner::getCleaner)
                .toList();

        return toResponse(booking, cleaners);
    }

    // GET
    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));

        List<Cleaner> cleaners = booking.getBookingCleaners()
                .stream()
                .map(BookingCleaner::getCleaner)
                .toList();

        return toResponse(booking, cleaners);
    }

    // MAPPER
    private BookingResponse toResponse(Booking booking, List<Cleaner> cleaners) {

        return BookingResponse.builder()
                .id(booking.getId())
                .startDateTime(booking.getStartDateTime())
                .endDateTime(booking.getEndDateTime())
                .durationHours(booking.getDurationHours())
                .requiredCleaners(booking.getRequiredCleaners())
                .customerName(booking.getCustomerName())
                .customerEmail(booking.getCustomerEmail())
                .customerPhone(booking.getCustomerPhone())
                .address(booking.getAddress())
                .notes(booking.getNotes())
                .status(booking.getStatus())
                .vehicle(
                        BookingResponse.VehicleSummary.builder()
                                .vehicleId(booking.getVehicle().getId())
                                .plate(booking.getVehicle().getLicensePlate())
                                .build()
                )
                .assignedCleaners(
                        cleaners.stream().map(c ->
                                BookingResponse.CleanerSummary.builder()
                                        .cleanerId(c.getId())
                                        .name(c.getName())
                                        .email(c.getEmail())
                                        .build()
                        ).toList()
                )
                .version(booking.getVersion())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}