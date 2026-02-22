package com.cleaningservice.repository;

import com.cleaningservice.domain.entity.BookingCleaner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingCleanerRepository extends JpaRepository<BookingCleaner, Long> {

    @Modifying
    @Query("DELETE FROM BookingCleaner bc WHERE bc.booking.id = :bookingId")
    void deleteByBookingId(@Param("bookingId") Long bookingId);
}
