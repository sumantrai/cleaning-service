package com.cleaningservice.service;

import com.cleaningservice.domain.entity.Booking;
import com.cleaningservice.domain.entity.Cleaner;
import com.cleaningservice.domain.entity.Vehicle;
import com.cleaningservice.domain.enums.BookingStatus;
import com.cleaningservice.exception.NoAvailableCleanersException;
import com.cleaningservice.repository.BookingRepository;
import com.cleaningservice.repository.CleanerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CleanerSelectionService Unit Tests")
class CleanerSelectionServiceTest {

    @Mock CleanerRepository cleanerRepository;
    @Mock BookingRepository bookingRepository;

    @InjectMocks CleanerSelectionService cleanerSelectionService;

    private Vehicle vehicleA;
    private Vehicle vehicleB;
    private List<Cleaner> allCleaners;

    @BeforeEach
    void setUp() {

        vehicleA = Vehicle.builder().id(1L).name("Vehicle Alpha").licensePlate("CS-001").build();
        vehicleB = Vehicle.builder().id(2L).name("Vehicle Bravo").licensePlate("CS-002").build();

        allCleaners = new ArrayList<>();

        // Vehicle A → cleaners 1–5
        for (long i = 1; i <= 5; i++) {
            allCleaners.add(Cleaner.builder()
                    .id(i)
                    .name("Alpha-" + i)
                    .email("a" + i + "@test.com")
                    .vehicle(vehicleA)
                    .active(true)
                    .build());
        }

        // Vehicle B → cleaners 6–10
        for (long i = 6; i <= 10; i++) {
            allCleaners.add(Cleaner.builder()
                    .id(i)
                    .name("Bravo-" + (i - 5))
                    .email("b" + i + "@test.com")
                    .vehicle(vehicleB)
                    .active(true)
                    .build());
        }
    }

    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Should select correct number of cleaners from same vehicle")
    void shouldSelectCleanersFromSameVehicle() {

        LocalDateTime start = LocalDateTime.of(2025, 6, 16, 10, 0);
        LocalDateTime end   = start.plusHours(2);

        given(cleanerRepository.findAllActiveWithVehicle()).willReturn(allCleaners);

        // default → no conflicts
        given(bookingRepository.findConflictingBookingsForCleaner(anyLong(), any(), any(), any()))
                .willReturn(Collections.emptyList());

        List<Cleaner> result =
                cleanerSelectionService.findAvailableCleanerGroup(start, end, 3, null);

        assertThat(result).hasSize(3);

        long distinctVehicles = result.stream()
                .map(c -> c.getVehicle().getId())
                .distinct()
                .count();

        assertThat(distinctVehicles).isEqualTo(1);
    }

    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Should throw when no vehicle has enough free cleaners")
    void shouldThrowWhenNoVehicleHasEnoughFreeCleaners() {

        LocalDateTime start = LocalDateTime.of(2025, 6, 16, 10, 0);
        LocalDateTime end   = start.plusHours(2);

        given(cleanerRepository.findAllActiveWithVehicle()).willReturn(allCleaners);

        // everyone busy
        given(bookingRepository.findConflictingBookingsForCleaner(anyLong(), any(), any(), any()))
                .willReturn(List.of(buildConflictingBooking(start, end)));

        assertThatThrownBy(() ->
                cleanerSelectionService.findAvailableCleanerGroup(start, end, 2, null))
                .isInstanceOf(NoAvailableCleanersException.class)
                .hasMessageContaining("No vehicle has");
    }

    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Should prefer vehicle with more free cleaners")
    void shouldPreferVehicleWithMostFreeCleaners() {

        LocalDateTime start = LocalDateTime.of(2025, 6, 16, 10, 0);
        LocalDateTime end   = start.plusHours(2);

        given(cleanerRepository.findAllActiveWithVehicle()).willReturn(allCleaners);

        // default → free
        given(bookingRepository.findConflictingBookingsForCleaner(anyLong(), any(), any(), any()))
                .willReturn(Collections.emptyList());

        // cleaners 1,2,3 → busy
        given(bookingRepository.findConflictingBookingsForCleaner(
                argThat(id -> id != null && id <= 3), any(), any(), any()))
                .willReturn(List.of(buildConflictingBooking(start, end)));

        List<Cleaner> result =
                cleanerSelectionService.findAvailableCleanerGroup(start, end, 2, null);

        assertThat(result).hasSize(2);

        // must be from vehicle B
        assertThat(result.get(0).getVehicle().getId()).isEqualTo(2L);
    }

    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Should return single cleaner when only 1 required")
    void shouldReturnSingleCleaner() {

        LocalDateTime start = LocalDateTime.of(2025, 6, 16, 14, 0);
        LocalDateTime end   = start.plusHours(2);

        given(cleanerRepository.findAllActiveWithVehicle()).willReturn(allCleaners);
        given(bookingRepository.findConflictingBookingsForCleaner(anyLong(), any(), any(), any()))
                .willReturn(Collections.emptyList());

        List<Cleaner> result =
                cleanerSelectionService.findAvailableCleanerGroup(start, end, 1, null);

        assertThat(result).hasSize(1);
    }

    // ─────────────────────────────────────────────

    @Test
    @DisplayName("isCleanerFree should return false when there is a conflict")
    void shouldReturnFalseWhenCleanerHasConflict() {

        LocalDateTime start = LocalDateTime.of(2025, 6, 16, 10, 0);
        LocalDateTime end   = start.plusHours(2);

        given(bookingRepository.findConflictingBookingsForCleaner(eq(1L), any(), any(), isNull()))
                .willReturn(List.of(buildConflictingBooking(start, end)));

        assertThat(cleanerSelectionService.isCleanerFree(1L, start, end, null))
                .isFalse();
    }

    @Test
    @DisplayName("isCleanerFree should return true when no conflict")
    void shouldReturnTrueWhenCleanerIsFree() {

        LocalDateTime start = LocalDateTime.of(2025, 6, 16, 15, 0);
        LocalDateTime end   = start.plusHours(2);

        given(bookingRepository.findConflictingBookingsForCleaner(eq(1L), any(), any(), isNull()))
                .willReturn(Collections.emptyList());

        assertThat(cleanerSelectionService.isCleanerFree(1L, start, end, null))
                .isTrue();
    }

    // ─────────────────────────────────────────────

    private Booking buildConflictingBooking(LocalDateTime start, LocalDateTime end) {
        return Booking.builder()
                .id(999L)
                .startDateTime(start)
                .endDateTime(end)
                .durationHours(2)
                .requiredCleaners(1)
                .customerName("Test")
                .customerEmail("t@t.com")
                .address("Test Address")
                .status(BookingStatus.CONFIRMED)
                .build();
    }
}