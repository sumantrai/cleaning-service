package com.cleaningservice.util;

import com.cleaningservice.config.BusinessProperties;
import com.cleaningservice.domain.entity.Booking;
import com.cleaningservice.dto.response.TimeSlotDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TimeSlotUtil {

    private final BusinessProperties props;

    public List<TimeSlotDto> computeFreeSlots(LocalDate date, List<Booking> bookings) {

        LocalDateTime dayStart = date.atTime(props.getWorkStartHour(), 0);
        LocalDateTime dayEnd   = date.atTime(props.getWorkEndHour(), 0);

        List<Interval> busyIntervals = bookings.stream()
                .sorted(Comparator.comparing(Booking::getStartDateTime))
                .map(b -> new Interval(
                        b.getStartDateTime().minusMinutes(props.getBreakMinutes()),
                        b.getEndDateTime().plusMinutes(props.getBreakMinutes())))
                .map(i -> clamp(i, dayStart, dayEnd))
                .toList();

        List<Interval> mergedBusy = mergeIntervals(busyIntervals);
        List<Interval> freeIntervals = invertIntervals(mergedBusy, dayStart, dayEnd);

        List<TimeSlotDto> slots = new ArrayList<>();

        for (Interval free : freeIntervals) {
            for (int duration : props.getValidDurations()) {
                slots.addAll(generateSlotsInInterval(free, duration, date));
            }
        }

        slots.sort(Comparator.comparing(TimeSlotDto::getStart));
        return slots;
    }

    public boolean isAvailableFor(LocalDate date,
                                  LocalDateTime requestedStart,
                                  int durationHours,
                                  List<Booking> existingBookings) {

        LocalDateTime requestedEnd = requestedStart.plusHours(durationHours);

        LocalDateTime workStart = date.atTime(props.getWorkStartHour(), 0);
        LocalDateTime workEnd   = date.atTime(props.getWorkEndHour(), 0);

        if (requestedStart.isBefore(workStart) || requestedEnd.isAfter(workEnd)) {
            return false;
        }

        for (Booking b : existingBookings) {

            LocalDateTime busyStart =
                    b.getStartDateTime().minusMinutes(props.getBreakMinutes());

            LocalDateTime busyEnd =
                    b.getEndDateTime().plusMinutes(props.getBreakMinutes());

            if (requestedStart.isBefore(busyEnd) && requestedEnd.isAfter(busyStart)) {
                return false;
            }
        }

        return true;
    }

    // ─────────────────────────────────────────────
    // Slot generation
    // ─────────────────────────────────────────────

    private List<TimeSlotDto> generateSlotsInInterval(
            Interval free,
            int durationHours,
            LocalDate date) {

        List<TimeSlotDto> slots = new ArrayList<>();

        LocalDateTime workStart = date.atTime(props.getWorkStartHour(), 0);
        LocalDateTime workEnd   = date.atTime(props.getWorkEndHour(), 0);

        LocalDateTime slotStart = free.start;

        if (slotStart.isBefore(workStart)) {
            slotStart = workStart;
        }

        while (true) {

            LocalDateTime slotEnd = slotStart.plusHours(durationHours);

            if (slotEnd.isAfter(free.end) || slotEnd.isAfter(workEnd)) {
                break;
            }

            slots.add(TimeSlotDto.builder()
                    .start(slotStart)
                    .end(slotEnd)
                    .durationHours(durationHours)
                    .build());

            slotStart = slotStart.plusMinutes(props.getBreakMinutes());
        }

        return slots;
    }

    // ─────────────────────────────────────────────
    // Interval helpers
    // ─────────────────────────────────────────────

    private List<Interval> mergeIntervals(List<Interval> intervals) {

        if (intervals.isEmpty()) return List.of();

        List<Interval> sorted = intervals.stream()
                .sorted(Comparator.comparing(i -> i.start))
                .toList();

        List<Interval> result = new ArrayList<>();
        Interval current = sorted.get(0);

        for (int i = 1; i < sorted.size(); i++) {

            Interval next = sorted.get(i);

            if (!next.start.isAfter(current.end)) {

                current = new Interval(
                        current.start,
                        max(current.end, next.end));

            } else {
                result.add(current);
                current = next;
            }
        }

        result.add(current);
        return result;
    }

    private List<Interval> invertIntervals(
            List<Interval> busyIntervals,
            LocalDateTime start,
            LocalDateTime end) {

        List<Interval> free = new ArrayList<>();
        LocalDateTime cursor = start;

        for (Interval busy : busyIntervals) {

            if (cursor.isBefore(busy.start)) {
                free.add(new Interval(cursor, busy.start));
            }

            if (busy.end.isAfter(cursor)) {
                cursor = busy.end;
            }
        }

        if (cursor.isBefore(end)) {
            free.add(new Interval(cursor, end));
        }

        return free;
    }

    private Interval clamp(Interval i, LocalDateTime min, LocalDateTime max) {

        LocalDateTime start = i.start.isBefore(min) ? min : i.start;
        LocalDateTime end   = i.end.isAfter(max)    ? max : i.end;

        return new Interval(start, end);
    }

    private LocalDateTime max(LocalDateTime a, LocalDateTime b) {
        return a.isAfter(b) ? a : b;
    }

    private record Interval(LocalDateTime start, LocalDateTime end) {}
}