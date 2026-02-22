package com.cleaningservice.repository;

import com.cleaningservice.domain.entity.Booking;
import com.cleaningservice.domain.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Find all non-cancelled bookings on a given date.
     * Used for daily availability calculation.
     *
     * @param date the booking date
     * @return all active bookings on that date
     */
    @Query("""
        SELECT DISTINCT b FROM Booking b
        JOIN FETCH b.bookingCleaners bc
        JOIN FETCH bc.cleaner c
        JOIN FETCH c.vehicle
        WHERE CAST(b.startDateTime AS date) = :date
          AND b.status != 'CANCELLED'
        ORDER BY b.startDateTime
    """)
    List<Booking> findActiveBookingsByDate(@Param("date") LocalDate date);

    /**
     * Find all bookings for a specific cleaner on a given date.
     * Used to calculate individual cleaner's schedule and break validation.
     */
    @Query("""
        SELECT b FROM Booking b
        JOIN b.bookingCleaners bc
        WHERE bc.cleaner.id = :cleanerId
          AND CAST(b.startDateTime AS date) = :date
          AND b.status != 'CANCELLED'
        ORDER BY b.startDateTime
    """)
    List<Booking> findActiveBookingsByCleanerAndDate(
            @Param("cleanerId") Long cleanerId,
            @Param("date") LocalDate date);

    /**
     * Overlap detection query. 
     * Two time ranges [a,b] and [c,d] overlap when: a < d AND c < b
     * We also add 30-min buffer (breakBuffer) around existing bookings.
     *
     * Excludes the booking being updated (excludeId param).
     */
    @Query("""
        SELECT b FROM Booking b
        JOIN b.bookingCleaners bc
        WHERE bc.cleaner.id = :cleanerId
          AND b.status != 'CANCELLED'
          AND (:excludeId IS NULL OR b.id != :excludeId)
          AND b.startDateTime < :effectiveEnd
          AND b.endDateTime > :effectiveStart
    """)
    List<Booking> findConflictingBookingsForCleaner(
            @Param("cleanerId") Long cleanerId,
            @Param("effectiveStart") LocalDateTime effectiveStart,
            @Param("effectiveEnd") LocalDateTime effectiveEnd,
            @Param("excludeId") Long excludeId);
}
