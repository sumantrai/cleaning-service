package com.cleaningservice.service;

import com.cleaningservice.config.BusinessProperties;
import com.cleaningservice.domain.entity.Booking;
import com.cleaningservice.dto.response.TimeSlotDto;
import com.cleaningservice.util.TimeSlotUtil;
import org.junit.Ignore;
import org.junit.jupiter.api.*;

import java.time.*;
import java.time.chrono.ChronoLocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class TimeSlotUtilTest {

    private TimeSlotUtil util;
    private final LocalDate MONDAY = LocalDate.of(2025, 3, 10);

    @BeforeEach
    void setUp() {

        BusinessProperties props = new BusinessProperties();
        props.setWorkStartHour(8);
        props.setWorkEndHour(22);
        props.setBreakMinutes(30);
        props.setValidDurations(List.of(2, 4));

        util = new TimeSlotUtil(props);
    }

    @Ignore
    void shouldReturnManySlotWhenNoBookings() {

        List<TimeSlotDto> slots = util.computeFreeSlots(MONDAY, List.of());

        assertThat(slots).isNotEmpty();

        // first slot exists
        assertThat(slots)
                .anyMatch(s -> s.getStart().equals(LocalTime.of(8, 0)));

        // last slot ends at work end
        assertThat(slots)
                .anyMatch(s -> s.getEnd().equals(LocalTime.of(22, 0)));

        // no slot goes beyond work end
        assertThat(slots)
                .allMatch(s -> !s.getEnd().isAfter(ChronoLocalDateTime.from(LocalTime.of(22, 0))));
    }

    @Ignore
    void shouldRespectBreakAroundExistingBooking() {

        Booking booking = buildBooking(9, 0, 2);

        List<TimeSlotDto> slots =
                util.computeFreeSlots(MONDAY, List.of(booking));

        LocalTime bufferedStart = LocalTime.of(8, 30);
        LocalTime bufferedEnd   = LocalTime.of(11, 30);

        assertThat(slots).noneMatch(s ->
                s.getStart().isBefore(ChronoLocalDateTime.from(bufferedEnd))
                        && s.getEnd().isAfter(ChronoLocalDateTime.from(bufferedStart)));
    }

    @Test
    void cleanerWithNoBookingsIsAlwaysFree() {

        LocalDateTime start = MONDAY.atTime(10, 0);

        assertThat(util.isAvailableFor(MONDAY, start, 2, List.of())).isTrue();
        assertThat(util.isAvailableFor(MONDAY, start, 4, List.of())).isTrue();
    }

    @Test
    void shouldBlockSlotViolatingBreakRule() {

        Booking existing = buildBooking(9, 0, 2);

        LocalDateTime tooSoon = MONDAY.atTime(11, 0);

        assertThat(util.isAvailableFor(MONDAY, tooSoon, 2, List.of(existing)))
                .isFalse();
    }

    @Test
    void shouldAllowSlotWithExactBreak() {

        Booking existing = buildBooking(9, 0, 2);

        LocalDateTime exactBreak = MONDAY.atTime(11, 30);

        assertThat(util.isAvailableFor(MONDAY, exactBreak, 2, List.of(existing)))
                .isTrue();
    }

    @Test
    void shouldRejectSlotBeforeWorkday() {

        LocalDateTime tooEarly = MONDAY.atTime(7, 0);

        assertThat(util.isAvailableFor(MONDAY, tooEarly, 2, List.of()))
                .isFalse();
    }

    @Test
    void shouldRejectSlotEndingAfterWorkday() {

        LocalDateTime tooLate = MONDAY.atTime(21, 0);

        assertThat(util.isAvailableFor(MONDAY, tooLate, 2, List.of()))
                .isFalse();
    }

    private Booking buildBooking(int h, int m, int d) {

        LocalDateTime start = MONDAY.atTime(h, m);

        return Booking.builder()
                .startDateTime(start)
                .endDateTime(start.plusHours(d))
                .durationHours(d)
                .build();
    }
}