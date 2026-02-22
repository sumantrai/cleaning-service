package com.cleaningservice.service;

import com.cleaningservice.domain.entity.Booking;
import com.cleaningservice.domain.entity.Cleaner;
import com.cleaningservice.dto.request.AvailabilityRequest;
import com.cleaningservice.dto.response.*;
import com.cleaningservice.exception.InvalidBookingException;
import com.cleaningservice.repository.BookingRepository;
import com.cleaningservice.repository.CleanerRepository;
import com.cleaningservice.util.BookingTimeValidator;
import com.cleaningservice.util.TimeSlotGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AvailabilityService {

    private final CleanerRepository cleanerRepository;
    private final BookingRepository bookingRepository;
    private final CleanerSelectionService cleanerSelectionService;

    public AvailabilityResponse checkAvailability(AvailabilityRequest request) {
        validateAvailabilityRequest(request);

        if (request.getStartTime() != null) {
            return checkSlotAvailability(request);
        } else {
            return checkDayAvailability(request.getDate());
        }
    }

    private AvailabilityResponse checkDayAvailability(LocalDate date) {

        if (!BookingTimeValidator.isWorkingDay(date)) {
            return AvailabilityResponse.builder()
                    .date(date)
                    .cleanerAvailabilities(List.of())
                    .totalAvailableCleaners(0)
                    .build();
        }

        List<Booking> dayBookings = bookingRepository.findActiveBookingsByDate(date);

        Map<Long, List<Booking>> bookingsByCleanerId = dayBookings.stream()
                .flatMap(b -> b.getBookingCleaners().stream())
                .collect(Collectors.groupingBy(
                        bc -> bc.getCleaner().getId(),
                        Collectors.mapping(bc -> bc.getBooking(), Collectors.toList())
                ));

        List<Cleaner> allCleaners = cleanerRepository.findAllActiveWithVehicle();

        List<CleanerAvailabilityDto> availabilities = allCleaners.stream().map(cleaner -> {

            List<Booking> cleanerBookings =
                    bookingsByCleanerId.getOrDefault(cleaner.getId(), List.of());

            List<TimeSlotDto> freeSlots =
                    TimeSlotGenerator.generateFreeSlots(date, cleanerBookings);

            return CleanerAvailabilityDto.builder()
                    .cleanerId(cleaner.getId())
                    .cleanerName(cleaner.getName())
                    .vehicleId(cleaner.getVehicle().getId())
                    .vehicleName(cleaner.getVehicle().getName())
                    .available(!freeSlots.isEmpty())
                    .freeSlots(freeSlots)
                    .build();

        }).toList();

        long totalAvailable = availabilities.stream()
                .filter(CleanerAvailabilityDto::isAvailable)
                .count();

        return AvailabilityResponse.builder()
                .date(date)
                .cleanerAvailabilities(availabilities)
                .totalAvailableCleaners((int) totalAvailable)
                .build();
    }

    private AvailabilityResponse checkSlotAvailability(AvailabilityRequest request) {

        LocalDate date = request.getDate();
        LocalTime startTime = request.getStartTime();
        int durationHours = request.getDurationHours();

        LocalDateTime slotStart = date.atTime(startTime);
        LocalDateTime slotEnd = slotStart.plusHours(durationHours);

        BookingTimeValidator.validateBookingTime(slotStart, durationHours);

        List<Cleaner> freeCleaners =
                cleanerSelectionService.findAllFreeCleaners(slotStart, slotEnd, null);

        Map<Long, List<Cleaner>> freeByVehicle = freeCleaners.stream()
                .collect(Collectors.groupingBy(c -> c.getVehicle().getId()));

        int requiredCleaners = request.getRequiredCleaners() != null
                ? request.getRequiredCleaners()
                : 1;

        List<VehicleGroupAvailabilityDto> vehicleGroups = freeByVehicle.entrySet().stream()
                .map(entry -> {

                    List<Cleaner> vehicleFreeCleaners = entry.getValue();

                    List<CleanerAvailabilityDto> cleanerDtos = vehicleFreeCleaners.stream()
                            .map(c -> CleanerAvailabilityDto.builder()
                                    .cleanerId(c.getId())
                                    .cleanerName(c.getName())
                                    .vehicleId(c.getVehicle().getId())
                                    .vehicleName(c.getVehicle().getName())
                                    .available(true)
                                    .freeSlots(List.of(
                                            TimeSlotDto.builder()
                                                    .start(slotStart)
                                                    .end(slotEnd)
                                                    .durationHours(durationHours)
                                                    .build()
                                    ))
                                    .build())
                            .toList();

                    return VehicleGroupAvailabilityDto.builder()
                            .vehicleId(vehicleFreeCleaners.get(0).getVehicle().getId())
                            .vehicleName(vehicleFreeCleaners.get(0).getVehicle().getName())
                            .availableCleaners(cleanerDtos)
                            .canFulfillRequest(vehicleFreeCleaners.size() >= requiredCleaners)
                            .build();

                })
                .sorted(Comparator.comparingLong(VehicleGroupAvailabilityDto::getVehicleId))
                .toList();

        List<CleanerAvailabilityDto> cleanerDtos = freeCleaners.stream()
                .map(c -> CleanerAvailabilityDto.builder()
                        .cleanerId(c.getId())
                        .cleanerName(c.getName())
                        .vehicleId(c.getVehicle().getId())
                        .vehicleName(c.getVehicle().getName())
                        .available(true)
                        .freeSlots(List.of(
                                TimeSlotDto.builder()
                                        .start(slotStart)
                                        .end(slotEnd)
                                        .durationHours(durationHours)
                                        .build()
                        ))
                        .build())
                .toList();

        return AvailabilityResponse.builder()
                .date(date)
                .requestedStartTime(startTime)
                .requestedDurationHours(durationHours)
                .cleanerAvailabilities(cleanerDtos)
                .vehicleGroups(vehicleGroups)
                .totalAvailableCleaners(freeCleaners.size())
                .build();
    }

    private void validateAvailabilityRequest(AvailabilityRequest request) {

        if (request.getDate() == null) {
            throw new InvalidBookingException("date is required");
        }

        if (request.getStartTime() != null) {

            if (request.getDurationHours() == null) {
                throw new InvalidBookingException(
                        "durationHours is required when startTime is provided");
            }

            if (request.getDurationHours() != 2 && request.getDurationHours() != 4) {
                throw new InvalidBookingException("durationHours must be 2 or 4");
            }
        }

        if (request.getRequiredCleaners() != null &&
                (request.getRequiredCleaners() < 1 || request.getRequiredCleaners() > 3)) {

            throw new InvalidBookingException("requiredCleaners must be between 1 and 3");
        }
    }
}