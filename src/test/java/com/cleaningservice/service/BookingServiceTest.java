package com.cleaningservice.service;

import com.cleaningservice.domain.entity.*;
import com.cleaningservice.domain.enums.BookingStatus;
import com.cleaningservice.dto.request.BookingCreateRequest;
import com.cleaningservice.dto.response.BookingResponse;
import com.cleaningservice.exception.InvalidBookingException;
import com.cleaningservice.exception.ResourceNotFoundException;
import com.cleaningservice.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock BookingRepository bookingRepository;
    @Mock CleanerSelectionService cleanerSelectionService;
    @InjectMocks BookingService bookingService;

    private Vehicle vehicle;
    private List<Cleaner> mockCleaners;

    @BeforeEach
    void setUp() {

        vehicle = Vehicle.builder().id(1L).name("Vehicle").licensePlate("CS-1").build();

        mockCleaners = List.of(
                Cleaner.builder().id(1L).vehicle(vehicle).active(true).build()
        );
    }

    @Test
    void shouldCreateBookingSuccessfully() {

        BookingCreateRequest request = buildRequest();

        given(cleanerSelectionService.findAvailableCleanerGroup(any(), any(), anyInt(), any()))
                .willReturn(mockCleaners);

        given(bookingRepository.save(any()))
                .willAnswer(i -> buildSavedBooking(1L, request));

        BookingResponse response = bookingService.createBooking(request);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void shouldThrowArrayIndexWhenNoCleaner() {

        BookingCreateRequest request = buildRequest();

        given(cleanerSelectionService.findAvailableCleanerGroup(any(), any(), anyInt(), any()))
                .willReturn(List.of());

        assertThatThrownBy(() -> bookingService.createBooking(request))
                .isInstanceOf(ArrayIndexOutOfBoundsException.class);
    }

    @Test
    void shouldCancelBookingSuccessfully() {

        Booking booking = buildSavedBooking(5L, buildRequest());

        given(bookingRepository.findById(5L)).willReturn(Optional.of(booking));

        BookingResponse response = bookingService.cancelBooking(5L);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.CANCELLED);

        then(bookingRepository).should(never()).save(any());
    }

    @Test
    void shouldThrowWhenBookingNotFound() {

        given(bookingRepository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.cancelBooking(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldAllowCancellingAlreadyCancelledBooking() {

        Booking booking = buildSavedBooking(5L, buildRequest());
        booking.cancel();

        given(bookingRepository.findById(5L)).willReturn(Optional.of(booking));

        BookingResponse response = bookingService.cancelBooking(5L);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    private BookingCreateRequest buildRequest() {

        BookingCreateRequest r = new BookingCreateRequest();
        r.setStartDateTime(LocalDateTime.of(2025,6,16,10,0));
        r.setDurationHours(2);
        r.setRequiredCleaners(1);
        return r;
    }

    private Booking buildSavedBooking(Long id, BookingCreateRequest req) {

        return Booking.builder()
                .id(id)
                .startDateTime(req.getStartDateTime())
                .endDateTime(req.getStartDateTime().plusHours(req.getDurationHours()))
                .durationHours(req.getDurationHours())
                .status(BookingStatus.CONFIRMED)
                .vehicle(vehicle)
                .build();
    }
}