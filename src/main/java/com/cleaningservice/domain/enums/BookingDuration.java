package com.cleaningservice.domain.enums;

import com.cleaningservice.exception.InvalidBookingException;

public enum BookingDuration {
    TWO_HOURS(2),
    FOUR_HOURS(4);

    private final int hours;

    BookingDuration(int hours) { this.hours = hours; }

    public int getHours() { return hours; }

    public static BookingDuration fromHours(int hours) {
        for (BookingDuration d : values()) {
            if (d.hours == hours) return d;
        }
        throw new InvalidBookingException("Duration must be 2 or 4 hours, got: " + hours);
    }
}
