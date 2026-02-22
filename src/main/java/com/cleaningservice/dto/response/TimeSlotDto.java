package com.cleaningservice.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TimeSlotDto {

    private LocalDateTime start;
    private LocalDateTime end;

    private Integer durationHours;
}