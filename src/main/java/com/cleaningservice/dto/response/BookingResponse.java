package com.cleaningservice.dto.response;

import com.cleaningservice.domain.enums.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Complete booking details")
public class BookingResponse {

    private Long id;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private Integer durationHours;
    private Integer requiredCleaners;

    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String address;
    private String notes;

    private BookingStatus status;

    private VehicleSummary vehicle;

    @Schema(description = "Cleaners assigned to this booking")
    private List<CleanerSummary> assignedCleaners;

    private Long version;              // REQUIRED for optimistic locking

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CleanerSummary {

        private Long cleanerId;        //  matches BookingService
        private String name;
        private String email;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VehicleSummary {

        private Long vehicleId;        //  matches BookingService
        private String plate;
    }
}