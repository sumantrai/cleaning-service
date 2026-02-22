package com.cleaningservice.service;

import com.cleaningservice.domain.entity.Cleaner;
import com.cleaningservice.domain.entity.Booking;
import com.cleaningservice.exception.NoAvailableCleanersException;
import com.cleaningservice.repository.BookingRepository;
import com.cleaningservice.repository.CleanerRepository;
import com.cleaningservice.util.TimeSlotGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Responsible for the "find N available cleaners from the same vehicle" algorithm.
 *
 * ============================================================
 * ALGORITHM: findAvailableCleanerGroup
 * ============================================================
 * Goal: Given a requested (startTime, endTime, requiredCleaners),
 *       find a group of exactly `requiredCleaners` cleaners that:
 *         1) Are all from the SAME vehicle
 *         2) Are all free for the requested slot (including 30-min break)
 *
 * Strategy: Group-by-vehicle, then filter
 *
 * Step 1: Load all active cleaners with their vehicle. O(C) where C=25 cleaners.
 * Step 2: Group cleaners by vehicle. O(C)
 * Step 3: For each vehicle (V=5), for each cleaner (5 per vehicle):
 *           - Query their bookings on the date.           O(V * 5 * B)  B = avg bookings/day
 *           - Check if the slot is free.                 O(B)
 * Step 4: Collect vehicles where count(free cleaners) >= requiredCleaners.
 * Step 5: From eligible vehicles, pick the one with the MOST free cleaners
 *         (load balancing heuristic — spread bookings across vehicles).
 * Step 6: From that vehicle's free cleaners, take exactly requiredCleaners.
 *
 * Complexity: O(C + V * K * B) ≈ O(C * B)
 *   C = 25 cleaners, V = 5 vehicles, K = 5 cleaners/vehicle, B = bookings/day
 *   In practice this is O(25 * small_number) = effectively constant.
 *
 * Concurrency: The booking creation is wrapped in a @Transactional + pessimistic
 * query pattern so two concurrent requests cannot both claim the same cleaner.
 * The overlap detection query uses a direct DB query each time, so stale in-memory
 * state is not a concern.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CleanerSelectionService {

    private final CleanerRepository cleanerRepository;
    private final BookingRepository bookingRepository;

    /**
     * Finds a group of available cleaners from the same vehicle.
     *
     * @param startDateTime    requested booking start
     * @param endDateTime      requested booking end
     * @param requiredCleaners number of cleaners needed
     * @param excludeBookingId booking ID to exclude (for updates), or null
     * @return list of selected cleaners (size == requiredCleaners)
     * @throws NoAvailableCleanersException if no eligible vehicle group exists
     */
    @Transactional(readOnly = true)
    public List<Cleaner> findAvailableCleanerGroup(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            int requiredCleaners,
            Long excludeBookingId) {

        log.debug("Finding {} cleaners for slot {} – {}", requiredCleaners, startDateTime, endDateTime);

        // Step 1 & 2: Load all cleaners grouped by vehicle
        List<Cleaner> allCleaners = cleanerRepository.findAllActiveWithVehicle();
        Map<Long, List<Cleaner>> byVehicle = allCleaners.stream()
            .collect(Collectors.groupingBy(c -> c.getVehicle().getId()));

        // Step 3 & 4: For each vehicle, find which cleaners are free
        // We use a JPQL query per-cleaner to get their bookings, then check slot availability.
        // In production, this could be batched, but with only 25 cleaners it's fast enough.

        // Vehicle ID -> list of free cleaners for the slot
        Map<Long, List<Cleaner>> freeCleanersByVehicle = new LinkedHashMap<>();

        for (Map.Entry<Long, List<Cleaner>> entry : byVehicle.entrySet()) {
            Long vehicleId = entry.getKey();
            List<Cleaner> vehicleCleaners = entry.getValue();
            List<Cleaner> freeCleaners = new ArrayList<>();

            for (Cleaner cleaner : vehicleCleaners) {
                if (isCleanerFree(cleaner.getId(), startDateTime, endDateTime, excludeBookingId)) {
                    freeCleaners.add(cleaner);
                }
            }

            if (freeCleaners.size() >= requiredCleaners) {
                freeCleanersByVehicle.put(vehicleId, freeCleaners);
            }
        }

        if (freeCleanersByVehicle.isEmpty()) {
            throw new NoAvailableCleanersException(
                "No vehicle has " + requiredCleaners + " available cleaner(s) for the slot "
                + startDateTime + " – " + endDateTime
                + ". Try a different time or date.");
        }

        // Step 5: Load-balancing — pick vehicle with MOST free cleaners
        // This spreads bookings evenly, avoiding overloading a single team.
        List<Cleaner> bestGroup = freeCleanersByVehicle.values().stream()
            .max(Comparator.comparingInt(List::size))
            .orElseThrow();

        // Step 6: Take exactly the required number (first N by ID = deterministic)
        List<Cleaner> selected = bestGroup.subList(0, requiredCleaners);
        log.info("Selected cleaners {} from vehicle {} for slot {} – {}",
            selected.stream().map(Cleaner::getId).toList(),
            selected.get(0).getVehicle().getId(),
            startDateTime, endDateTime);

        return selected;
    }

    /**
     * Checks if a single cleaner is available for the given slot.
     * Queries the DB directly to avoid stale data in concurrent scenarios.
     *
     * The overlap check includes the 30-minute break buffer:
     *   effectiveStart = requestedStart - 30min  (preceding booking must end 30min before)
     *   effectiveEnd   = requestedEnd + 30min    (following booking must start 30min after)
     *
     * This means a cleaner with booking 08:00–10:00 is NOT free for 10:00–12:00
     * because the required break pushes the earliest next start to 10:30.
     */
    public boolean isCleanerFree(
            Long cleanerId,
            LocalDateTime requestedStart,
            LocalDateTime requestedEnd,
            Long excludeBookingId) {

        // Expand window by break time in both directions for conflict check
        LocalDateTime effectiveStart = requestedStart.minusMinutes(30);
        LocalDateTime effectiveEnd   = requestedEnd.plusMinutes(30);

        List<Booking> conflicts = bookingRepository.findConflictingBookingsForCleaner(
            cleanerId, effectiveStart, effectiveEnd, excludeBookingId);

        return conflicts.isEmpty();
    }

    /**
     * Returns all free cleaners (not necessarily same vehicle) for a slot.
     * Used for single-cleaner booking or reporting.
     */
    @Transactional(readOnly = true)
    public List<Cleaner> findAllFreeCleaners(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            Long excludeBookingId) {

        return cleanerRepository.findAllActiveWithVehicle().stream()
            .filter(c -> isCleanerFree(c.getId(), startDateTime, endDateTime, excludeBookingId))
            .collect(Collectors.toList());
    }
}
