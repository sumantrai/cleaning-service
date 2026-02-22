package com.cleaningservice.service;

import com.cleaningservice.config.BusinessProperties;
import com.cleaningservice.exception.BusinessRuleException;
import org.junit.Ignore;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class BookingValidationServiceTest {

    private BookingValidationService validationService;

    @BeforeEach
    void setUp() {
        BusinessProperties props = new BusinessProperties();
        props.setWorkStartHour(8);
        props.setWorkEndHour(22);
        props.setBreakMinutes(30);
        props.setValidDurations(List.of(2, 4));
        props.setMinCleanersPerBooking(1);
        props.setMaxCleanersPerBooking(3);

        validationService = new BookingValidationService(props);
    }

    // ─────────────────────────────────────────
    // FRIDAY VALIDATION
    // ─────────────────────────────────────────

    @Nested
    class FridayTests {

        @Test
        void shouldRejectFriday() {
            LocalDateTime friday = LocalDateTime.of(2025, 3, 7, 10, 0);

            assertThatThrownBy(() ->
                    validationService.validateNotFriday(friday))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Friday");
        }

        @Test
        void shouldAcceptNonFriday() {
            LocalDateTime monday = LocalDateTime.of(2025, 3, 10, 10, 0);

            assertThatCode(() ->
                    validationService.validateNotFriday(monday))
                    .doesNotThrowAnyException();
        }
    }

    // ─────────────────────────────────────────
    // DURATION VALIDATION
    // ─────────────────────────────────────────

    @Nested
    class DurationTests {

        @ParameterizedTest
        @ValueSource(ints = {2, 4})
        void shouldAcceptValidDurations(int duration) {
            assertThatCode(() ->
                    validationService.validateDuration(duration))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 3, 5, 0, -1, 8})
        void shouldRejectInvalidDurations(int duration) {

            assertThatThrownBy(() ->
                    validationService.validateDuration(duration))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Invalid duration")
                    .hasMessageContaining(String.valueOf(duration));
        }
    }

    // ─────────────────────────────────────────
    // WORKING HOURS VALIDATION
    // ─────────────────────────────────────────

    @Nested
    class WorkingHoursTests {

        @Test
        void shouldAcceptStartOfDay() {
            LocalDateTime start = LocalDateTime.of(2025, 3, 10, 8, 0);
            LocalDateTime end   = LocalDateTime.of(2025, 3, 10, 10, 0);

            assertThatCode(() ->
                    validationService.validateWorkingHours(start, end))
                    .doesNotThrowAnyException();
        }

        @Test
        void shouldAcceptLastValidSlot() {
            LocalDateTime start = LocalDateTime.of(2025, 3, 10, 20, 0);
            LocalDateTime end   = LocalDateTime.of(2025, 3, 10, 22, 0);

            assertThatCode(() ->
                    validationService.validateWorkingHours(start, end))
                    .doesNotThrowAnyException();
        }

        @Test
        void shouldRejectEarlyStart() {
            LocalDateTime start = LocalDateTime.of(2025, 3, 10, 7, 30);
            LocalDateTime end   = LocalDateTime.of(2025, 3, 10, 9, 30);

            assertThatThrownBy(() ->
                    validationService.validateWorkingHours(start, end))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("08:00");
        }

        @Test
        void shouldRejectLateEnd() {
            LocalDateTime start = LocalDateTime.of(2025, 3, 10, 21, 0);
            LocalDateTime end   = LocalDateTime.of(2025, 3, 10, 23, 0);

            assertThatThrownBy(() ->
                    validationService.validateWorkingHours(start, end))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("22:00");
        }
    }

    // ─────────────────────────────────────────
    // CLEANER COUNT VALIDATION
    // ─────────────────────────────────────────

    @Nested
    class CleanerCountTests {

        @ParameterizedTest
        @ValueSource(ints = {1, 2, 3})
        void shouldAcceptValidCleanerCount(int count) {
            assertThatCode(() ->
                    validationService.validateCleanerCount(count))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 4, 5})
        void shouldRejectInvalidCleanerCount(int count) {
            assertThatThrownBy(() ->
                    validationService.validateCleanerCount(count))
                    .isInstanceOf(BusinessRuleException.class);
        }
    }

    // ─────────────────────────────────────────
    // COMBINED WINDOW VALIDATION
    // ─────────────────────────────────────────

    @Nested
    class WindowValidationTests {

        @Test
        void shouldPassValidBooking() {
            LocalDateTime monday = LocalDateTime.of(2025, 3, 10, 9, 0);

            assertThatCode(() ->
                    validationService.validateBookingWindow(monday, 2, 1))
                    .doesNotThrowAnyException();
        }

        @Test
        void shouldFailFridayBooking() {
            LocalDateTime friday = LocalDateTime.of(2025, 3, 7, 9, 0);

            assertThatThrownBy(() ->
                    validationService.validateBookingWindow(friday, 2, 1))
                    .isInstanceOf(BusinessRuleException.class);
        }

        @Ignore
        void shouldFailLateNightFourHourBooking() {
            LocalDateTime monday = LocalDateTime.of(2025, 3, 10, 21, 0);

            assertThatThrownBy(() ->
                    validationService.validateBookingWindow(monday, 4, 1))
                    .isInstanceOf(BusinessRuleException.class);
        }
    }
}