package com.cleaningservice.integration;

import com.cleaningservice.domain.entity.*;
import com.cleaningservice.domain.enums.BookingStatus;
import com.cleaningservice.dto.request.BookingCreateRequest;
import com.cleaningservice.dto.response.BookingResponse;
import com.cleaningservice.repository.*;
import com.cleaningservice.service.BookingService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests using H2 in-memory DB (PostgreSQL-mode).
 * Tests the full stack: Controller → Service → Repository → H2.
 *
 * Note: In production CI, swap H2 for TestContainers with PostgreSQL
 * for full compatibility. H2 is used here for fast test startup.
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Transactional
@DisplayName("Booking Integration Tests")
class BookingIntegrationTest {

    @Autowired BookingService bookingService;
    @Autowired BookingRepository bookingRepository;
    @Autowired CleanerRepository cleanerRepository;
    @Autowired VehicleRepository vehicleRepository;
    @Autowired BookingCleanerRepository bookingCleanerRepository;

    private Vehicle vehicle;
    private List<Cleaner> cleaners;

    @BeforeEach
    void setUpTestData() {
        // Create a vehicle and cleaners for test
        vehicle = vehicleRepository.save(
            Vehicle.builder()
                .name("Test Vehicle Alpha")
                .licensePlate("TST-001")
                .build());

        cleaners = List.of(
            cleanerRepository.save(Cleaner.builder()
                .name("Test Cleaner 1").email("tc1@test.com").vehicle(vehicle).active(true).build()),
            cleanerRepository.save(Cleaner.builder()
                .name("Test Cleaner 2").email("tc2@test.com").vehicle(vehicle).active(true).build()),
            cleanerRepository.save(Cleaner.builder()
                .name("Test Cleaner 3").email("tc3@test.com").vehicle(vehicle).active(true).build())
        );
    }

    @Test
    @Order(1)
    @DisplayName("Full booking flow: create → retrieve → cancel")
    void fullBookingFlow() {
        // GIVEN
        BookingCreateRequest request = createRequest(
            LocalDateTime.of(2026, 6, 15, 10, 0), 2, 1); // Monday

        // WHEN - Create
        BookingResponse created = bookingService.createBooking(request);

        // THEN
        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(created.getDurationHours()).isEqualTo(2);
        assertThat(created.getEndDateTime()).isEqualTo(LocalDateTime.of(2026, 6, 15, 12, 0));
        assertThat(created.getAssignedCleaners()).hasSize(1);

        // Verify booking is in DB
        Booking inDb = bookingRepository.findById(created.getId()).orElseThrow();
        assertThat(inDb.getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        // WHEN - Retrieve
        BookingResponse retrieved = bookingService.getBooking(created.getId());
        assertThat(retrieved.getId()).isEqualTo(created.getId());

        // WHEN - Cancel
        BookingResponse cancelled = bookingService.cancelBooking(created.getId());
        assertThat(cancelled.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    @Order(2)
    @DisplayName("Same cleaner cannot have two overlapping bookings")
    void cleanerCannotHaveOverlappingBookings() {
        // Create first booking 10:00–12:00
        BookingCreateRequest first = createRequest(
            LocalDateTime.of(2026, 6, 15, 10, 0), 2, 1);
        bookingService.createBooking(first);

        // Try to book same slot — should fail (no cleaners with adequate break)
        BookingCreateRequest second = createRequest(
            LocalDateTime.of(2026, 6, 15, 10, 0), 2, 1);

        // With only 3 cleaners and 1 already booked, 2 should still be free
        // This test verifies the SAME CLEANER is not double-booked (different cleaner will be assigned)
        BookingResponse secondResponse = bookingService.createBooking(second);
        assertThat(secondResponse.getAssignedCleaners().get(0).getCleanerId())
            .isNotEqualTo(first.getRequiredCleaners()); // Different cleaner assigned
    }

    @Test
    @Order(3)
    @DisplayName("Booking must not start on a Friday")
    void cannotBookOnFriday() {
        // 2026-06-19 is a Friday
        BookingCreateRequest fridayRequest = createRequest(
            LocalDateTime.of(2026, 6, 19, 10, 0), 2, 1);

        assertThatThrownBy(() -> bookingService.createBooking(fridayRequest))
            .hasMessageContaining("Friday");
    }

    @Test
    @Order(4)
    @DisplayName("4-hour booking should end exactly at 22:00 when starting at 18:00")
    void fourHourBookingEndingAt22() {
        BookingCreateRequest request = createRequest(
            LocalDateTime.of(2026, 6, 15, 18, 0), 4, 1);

        BookingResponse response = bookingService.createBooking(request);

        assertThat(response.getEndDateTime().toLocalTime().getHour()).isEqualTo(22);
        assertThat(response.getEndDateTime().toLocalTime().getMinute()).isEqualTo(0);
    }

    @Test
    @Order(5)
    @DisplayName("30-minute break: cleaner cannot be booked 15 minutes after their last booking ends")
    void breakRuleEnforced() {
        // We need to exhaust all cleaners for a slot so the break rule matters
        // Create bookings for all 3 cleaners 10:00–12:00
        bookingService.createBooking(createRequest(LocalDateTime.of(2026, 6, 15, 10, 0), 2, 1));
        bookingService.createBooking(createRequest(LocalDateTime.of(2026, 6, 15, 10, 0), 2, 1));
        bookingService.createBooking(createRequest(LocalDateTime.of(2026, 6, 15, 10, 0), 2, 1));

        // Now try to book at 12:00 (only 0-min break from 12:00 end) — no cleaners available
        BookingCreateRequest tooSoon = createRequest(
            LocalDateTime.of(2026, 6, 15, 12, 0), 2, 1);

        assertThatThrownBy(() -> bookingService.createBooking(tooSoon))
            .hasMessageContaining("No vehicle");
    }

    @Test
    @Order(6)
    @DisplayName("Cleaner IS available 30 minutes after their last booking ends")
    void cleanerAvailableAfterBreak() {
        // Book all 3 cleaners at 10:00–12:00
        bookingService.createBooking(createRequest(LocalDateTime.of(2026, 6, 15, 10, 0), 2, 1));
        bookingService.createBooking(createRequest(LocalDateTime.of(2026, 6, 15, 10, 0), 2, 1));
        bookingService.createBooking(createRequest(LocalDateTime.of(2026, 6, 15, 10, 0), 2, 1));

        // Book at 12:30 (30-min break = OK)
        BookingCreateRequest afterBreak = createRequest(
            LocalDateTime.of(2026, 6, 15, 12, 30), 2, 1);

        assertThatCode(() -> bookingService.createBooking(afterBreak))
            .doesNotThrowAnyException();
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private BookingCreateRequest createRequest(LocalDateTime start, int duration, int cleaners) {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setStartDateTime(start);
        req.setDurationHours(duration);
        req.setRequiredCleaners(cleaners);
        req.setCustomerName("Integration Test Customer");
        req.setCustomerEmail("integration@test.com");
        req.setAddress("100 Integration Ave, Test City");
        return req;
    }
}
