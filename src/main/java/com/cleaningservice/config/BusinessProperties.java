package com.cleaningservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Strongly-typed configuration for business rules.
 * Externalised to application.yml so rules can change without recompiling.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.business")
public class BusinessProperties {

    /** Hour (inclusive) when work starts – 08 */
    private int workStartHour = 8;

    /** Hour (inclusive) when all jobs must finish – 22 */
    private int workEndHour = 22;

    /** Mandatory gap between consecutive bookings for a cleaner, in minutes */
    private int breakMinutes = 30;

    /** Only these durations (in hours) are valid for a booking */
    private List<Integer> validDurations = List.of(2, 4);

    /** Maximum cleaners that can be assigned to one booking */
    private int maxCleanersPerBooking = 3;

    /** Minimum cleaners that can be assigned to one booking */
    private int minCleanersPerBooking = 1;

    /** Number of vehicles in the fleet */
    private int totalVehicles = 5;

    /** Fixed number of cleaners assigned to each vehicle */
    private int cleanersPerVehicle = 5;
}
