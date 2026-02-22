package com.cleaningservice.service;

import com.cleaningservice.config.BusinessProperties;
import com.cleaningservice.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Pure business rule validation – no DB calls, no side effects.
 * Separated into its own service to keep BookingService focused on orchestration
 * and to make validation independently testable.
 *
 * Each check throws a descriptive BusinessRuleException so the caller gets
 * an exact human-readable reason (important for API consumers and support tickets).
 */
@Service
@RequiredArgsConstructor
public class BookingValidationService {

    private final BusinessProperties props;

    /**
     * Validate all business rules for a new or updated booking time window.
     *
     * Rules checked (in priority order):
     * 1. No Friday bookings
     * 2. Duration must be 2 or 4 hours
     * 3. Start time ≥ 08:00
     * 4. End time ≤ 22:00
     * 5. Required cleaners 1–3
     */
    public void validateBookingWindow(LocalDateTime start, int durationHours, int requiredCleaners) {
        validateNotFriday(start);
        validateDuration(durationHours);

        LocalDateTime end = start.plusHours(durationHours);
        validateWorkingHours(start, end);
        validateCleanerCount(requiredCleaners);
    }

    public void validateNotFriday(LocalDateTime start) {
        if (start.getDayOfWeek() == DayOfWeek.FRIDAY) {
            throw new BusinessRuleException(
                    "Bookings are not available on Fridays. Please choose another day.");
        }
    }

    public void validateDuration(int durationHours) {
        if (!props.getValidDurations().contains(durationHours)) {
            throw new BusinessRuleException(
                    "Invalid duration: " + durationHours + " hours. " +
                    "Allowed durations are: " + props.getValidDurations());
        }
    }

    public void validateWorkingHours(LocalDateTime start, LocalDateTime end) {
        LocalTime workStart = LocalTime.of(props.getWorkStartHour(), 0);
        LocalTime workEnd   = LocalTime.of(props.getWorkEndHour(), 0);

        if (start.toLocalTime().isBefore(workStart)) {
            throw new BusinessRuleException(
                    "Booking cannot start before " + workStart + ". Requested: " + start.toLocalTime());
        }

        if (end.toLocalTime().isAfter(workEnd)) {
            throw new BusinessRuleException(
                    "Booking must finish by " + workEnd +
                    ". Requested end: " + end.toLocalTime() +
                    " (start=" + start.toLocalTime() + " + " + (end.getHour()-start.getHour()) + "h)");
        }
    }

    public void validateCleanerCount(int count) {
        if (count < props.getMinCleanersPerBooking() || count > props.getMaxCleanersPerBooking()) {
            throw new BusinessRuleException(
                    "Required cleaners must be between " + props.getMinCleanersPerBooking() +
                    " and " + props.getMaxCleanersPerBooking() + ". Got: " + count);
        }
    }

    /**
     * Validate that the date is not in the past (belt-and-suspenders check on top of @Future).
     */
    public void validateFutureDateTime(LocalDateTime start) {
        if (start.isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Booking start time must be in the future.");
        }
    }
}
