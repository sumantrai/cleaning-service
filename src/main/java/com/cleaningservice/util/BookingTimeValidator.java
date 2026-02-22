package com.cleaningservice.util;

import com.cleaningservice.exception.InvalidBookingException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Stateless utility for all time-based validation.
 *
 * Design: Pure static utility (no Spring bean needed) because these are
 * mathematical rules with no dependencies — testable in isolation without a container.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BookingTimeValidator {

    public static final LocalTime WORK_START = LocalTime.of(8, 0);
    public static final LocalTime WORK_END   = LocalTime.of(22, 0);
    public static final int BREAK_MINUTES    = 30;

    /**
     * Validates all business-rule constraints on a requested booking time.
     *
     * @param startDateTime  requested start
     * @param durationHours  2 or 4
     * @throws InvalidBookingException if any rule is violated
     */
    public static void validateBookingTime(LocalDateTime startDateTime, int durationHours) {
        if (startDateTime == null) {
            throw new InvalidBookingException("startDateTime must not be null");
        }

        // Rule: No Fridays
        if (startDateTime.getDayOfWeek() == DayOfWeek.FRIDAY) {
            throw new InvalidBookingException(
                "Bookings are not available on Fridays. Requested date: " + startDateTime.toLocalDate());
        }

        // Rule: Duration must be 2 or 4 hours
        if (durationHours != 2 && durationHours != 4) {
            throw new InvalidBookingException(
                "Duration must be exactly 2 or 4 hours. Provided: " + durationHours);
        }

        LocalTime startTime = startDateTime.toLocalTime();
        LocalDateTime endDateTime = startDateTime.plusHours(durationHours);
        LocalTime endTime = endDateTime.toLocalTime();

        // Rule: Start >= 08:00
        if (startTime.isBefore(WORK_START)) {
            throw new InvalidBookingException(
                "Booking must start at or after 08:00. Requested: " + startTime);
        }

        // Rule: End <= 22:00
        // Edge case: midnight wraps — we also check endDateTime is same day
        if (endDateTime.toLocalDate().isAfter(startDateTime.toLocalDate())
            || endTime.isAfter(WORK_END)) {
            throw new InvalidBookingException(
                "Booking must end by 22:00. A " + durationHours + "-hour booking starting at "
                + startTime + " ends at " + endTime);
        }
    }

    /**
     * Returns true if the cleaner has sufficient break between existingEnd and newStart.
     * The 30-minute break is required in BOTH directions.
     *
     * Concretely, we check that the gap between existing booking's end and new booking's
     * start (or vice versa) is >= 30 minutes.
     *
     * @param existingStart start of existing booking
     * @param existingEnd   end of existing booking
     * @param newStart      start of new booking
     * @param newEnd        end of new booking
     * @return true if there is NO conflict (including break time)
     */
    public static boolean hasAdequateBreak(
            LocalDateTime existingStart, LocalDateTime existingEnd,
            LocalDateTime newStart, LocalDateTime newEnd) {

        // New booking is entirely before existing (with 30-min break)
        if (newEnd.plusMinutes(BREAK_MINUTES).compareTo(existingStart) <= 0) {
            return true;
        }
        // New booking is entirely after existing (with 30-min break)
        if (existingEnd.plusMinutes(BREAK_MINUTES).compareTo(newStart) <= 0) {
            return true;
        }
        return false;
    }

    /**
     * Checks if a date is a working day (not Friday).
     */
    public static boolean isWorkingDay(java.time.LocalDate date) {
        return date.getDayOfWeek() != DayOfWeek.FRIDAY;
    }
}
