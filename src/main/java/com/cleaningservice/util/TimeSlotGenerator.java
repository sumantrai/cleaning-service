package com.cleaningservice.util;

import com.cleaningservice.domain.entity.Booking;
import com.cleaningservice.dto.response.TimeSlotDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TimeSlotGenerator {

    public static List<TimeSlotDto> generateFreeSlots(
            LocalDate date, List<Booking> existingBookings) {

        return generateFreeSlots(date, existingBookings, 2);
    }

    public static List<TimeSlotDto> generateFreeSlots(
            LocalDate date, List<Booking> existingBookings, int durationHours) {

        List<TimeSlotDto> freeSlots = new ArrayList<>();

        LocalTime cursor = BookingTimeValidator.WORK_START;
        LocalTime latestStart = BookingTimeValidator.WORK_END.minusHours(durationHours);

        while (!cursor.isAfter(latestStart)) {

            LocalDateTime slotStart = date.atTime(cursor);
            LocalDateTime slotEnd   = slotStart.plusHours(durationHours);

            if (isSlotFree(slotStart, slotEnd, existingBookings)) {

                freeSlots.add(
                        TimeSlotDto.builder()
                                .start(slotStart)
                                .end(slotEnd)
                                .durationHours(durationHours)
                                .build()
                );
            }

            cursor = cursor.plusHours(1);
        }

        return freeSlots;
    }

    public static boolean isSlotFree(
            LocalDateTime slotStart,
            LocalDateTime slotEnd,
            List<Booking> existingBookings) {

        for (Booking existing : existingBookings) {

            boolean adequateBreak =
                    BookingTimeValidator.hasAdequateBreak(
                            existing.getStartDateTime(),
                            existing.getEndDateTime(),
                            slotStart,
                            slotEnd
                    );

            if (!adequateBreak) {
                return false;
            }
        }
        return true;
    }
}