package com.cleaningservice.service;

import com.cleaningservice.exception.InvalidBookingException;
import com.cleaningservice.util.BookingTimeValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@DisplayName("BookingTimeValidator Unit Tests")
class BookingTimeValidatorTest {

    // ── Friday rejection ─────────────────────────────────────────────────────

    @Test
    @DisplayName("Should reject Friday bookings")
    void shouldRejectFridayBookings() {
        // 2025-06-20 is a Friday
        LocalDateTime friday = LocalDateTime.of(2025, 6, 20, 10, 0);
        assertThatThrownBy(() -> BookingTimeValidator.validateBookingTime(friday, 2))
            .isInstanceOf(InvalidBookingException.class)
            .hasMessageContaining("Friday");
    }

    // ── Duration validation ───────────────────────────────────────────────────

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 5, 6, 8})
    @DisplayName("Should reject invalid durations")
    void shouldRejectInvalidDurations(int duration) {
        LocalDateTime monday = LocalDateTime.of(2025, 6, 16, 10, 0);
        assertThatThrownBy(() -> BookingTimeValidator.validateBookingTime(monday, duration))
            .isInstanceOf(InvalidBookingException.class)
            .hasMessageContaining("Duration");
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    @DisplayName("Should accept valid durations 2 and 4")
    void shouldAcceptValidDurations(int duration) {
        LocalDateTime monday = LocalDateTime.of(2025, 6, 16, 10, 0);
        assertThatCode(() -> BookingTimeValidator.validateBookingTime(monday, duration))
            .doesNotThrowAnyException();
    }

    // ── Working hours ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should reject booking starting before 08:00")
    void shouldRejectBeforeWorkingHours() {
        LocalDateTime early = LocalDateTime.of(2025, 6, 16, 7, 30);
        assertThatThrownBy(() -> BookingTimeValidator.validateBookingTime(early, 2))
            .isInstanceOf(InvalidBookingException.class)
            .hasMessageContaining("08:00");
    }

    @Test
    @DisplayName("Should reject booking ending after 22:00")
    void shouldRejectAfterWorkingHours() {
        // 2-hour booking starting at 21:00 ends at 23:00 → invalid
        LocalDateTime lateStart = LocalDateTime.of(2025, 6, 16, 21, 0);
        assertThatThrownBy(() -> BookingTimeValidator.validateBookingTime(lateStart, 2))
            .isInstanceOf(InvalidBookingException.class)
            .hasMessageContaining("22:00");
    }

    @Test
    @DisplayName("Should accept booking exactly ending at 22:00 (edge case)")
    void shouldAcceptBookingEndingExactlyAt22() {
        // 2-hour booking at 20:00 ends exactly at 22:00 → valid
        LocalDateTime start = LocalDateTime.of(2025, 6, 16, 20, 0);
        assertThatCode(() -> BookingTimeValidator.validateBookingTime(start, 2))
            .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should accept 4-hour booking starting at 18:00, ending at 22:00")
    void shouldAcceptFourHourBookingEndingAt22() {
        LocalDateTime start = LocalDateTime.of(2025, 6, 16, 18, 0);
        assertThatCode(() -> BookingTimeValidator.validateBookingTime(start, 4))
            .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should reject 4-hour booking starting at 19:00 (ends at 23:00)")
    void shouldRejectFourHourBookingEndingAfter22() {
        LocalDateTime start = LocalDateTime.of(2025, 6, 16, 19, 0);
        assertThatThrownBy(() -> BookingTimeValidator.validateBookingTime(start, 4))
            .isInstanceOf(InvalidBookingException.class);
    }

    // ── Break validation ──────────────────────────────────────────────────────

    @Test
    @DisplayName("30-min break: no conflict when new booking starts 30min after existing ends")
    void shouldAllowBookingWith30MinBreak() {
        // Existing: 08:00–10:00, New: 10:30–12:30 → gap = 30min → OK
        LocalDateTime existStart = LocalDateTime.of(2025, 6, 16, 8, 0);
        LocalDateTime existEnd   = LocalDateTime.of(2025, 6, 16, 10, 0);
        LocalDateTime newStart   = LocalDateTime.of(2025, 6, 16, 10, 30);
        LocalDateTime newEnd     = LocalDateTime.of(2025, 6, 16, 12, 30);

        assertThat(BookingTimeValidator.hasAdequateBreak(existStart, existEnd, newStart, newEnd))
            .isTrue();
    }

    @Test
    @DisplayName("30-min break: conflict when new booking starts only 15min after existing ends")
    void shouldDetectInsufficientBreak() {
        // Existing: 08:00–10:00, New: 10:15–12:15 → gap = 15min → NOT OK
        LocalDateTime existStart = LocalDateTime.of(2025, 6, 16, 8, 0);
        LocalDateTime existEnd   = LocalDateTime.of(2025, 6, 16, 10, 0);
        LocalDateTime newStart   = LocalDateTime.of(2025, 6, 16, 10, 15);
        LocalDateTime newEnd     = LocalDateTime.of(2025, 6, 16, 12, 15);

        assertThat(BookingTimeValidator.hasAdequateBreak(existStart, existEnd, newStart, newEnd))
            .isFalse();
    }

    @Test
    @DisplayName("30-min break: conflict when bookings overlap directly")
    void shouldDetectOverlappingBookings() {
        // Existing: 10:00–12:00, New: 11:00–13:00 → overlap → NOT OK
        LocalDateTime existStart = LocalDateTime.of(2025, 6, 16, 10, 0);
        LocalDateTime existEnd   = LocalDateTime.of(2025, 6, 16, 12, 0);
        LocalDateTime newStart   = LocalDateTime.of(2025, 6, 16, 11, 0);
        LocalDateTime newEnd     = LocalDateTime.of(2025, 6, 16, 13, 0);

        assertThat(BookingTimeValidator.hasAdequateBreak(existStart, existEnd, newStart, newEnd))
            .isFalse();
    }

    @Test
    @DisplayName("Booking entirely before existing with adequate break")
    void shouldAllowBookingBeforeExistingWithBreak() {
        // New: 08:00–10:00, Existing: 10:30–12:30 → gap = 30min → OK
        LocalDateTime existStart = LocalDateTime.of(2025, 6, 16, 10, 30);
        LocalDateTime existEnd   = LocalDateTime.of(2025, 6, 16, 12, 30);
        LocalDateTime newStart   = LocalDateTime.of(2025, 6, 16, 8, 0);
        LocalDateTime newEnd     = LocalDateTime.of(2025, 6, 16, 10, 0);

        assertThat(BookingTimeValidator.hasAdequateBreak(existStart, existEnd, newStart, newEnd))
            .isTrue();
    }
}
