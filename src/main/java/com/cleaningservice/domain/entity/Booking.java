package com.cleaningservice.domain.entity;

import com.cleaningservice.domain.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"bookingCleaners", "vehicle"})
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "start_date_time", nullable = false)
    private LocalDateTime startDateTime;

    @Column(name = "duration_hours", nullable = false)
    private Integer durationHours;

    @Column(name = "end_date_time", nullable = false)
    private LocalDateTime endDateTime;

    @Column(name = "required_cleaners", nullable = false)
    private Integer requiredCleaners;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(name = "customer_phone")
    private String customerPhone;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private BookingStatus status = BookingStatus.CONFIRMED;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Version
    private Long version;

    @OneToMany(mappedBy = "booking",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @Builder.Default
    private List<BookingCleaner> bookingCleaners = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = updatedAt = LocalDateTime.now();
        recalculateEndTime();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
        recalculateEndTime();
    }

    // ✅ DOMAIN METHODS

    public void updateSchedule(LocalDateTime start, Integer duration) {
        this.startDateTime = start;
        this.durationHours = duration;
        recalculateEndTime();
    }

    public void updateDetails(Integer cleaners, String address, String notes, Vehicle vehicle) {
        this.requiredCleaners = cleaners;
        this.address = address;
        this.notes = notes;
        this.vehicle = vehicle;
    }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }

    public void addBookingCleaner(BookingCleaner bc) {
        bookingCleaners.add(bc);
        bc.setBooking(this);
    }

    public void clearBookingCleaners() {
        bookingCleaners.forEach(bc -> bc.setBooking(null));
        bookingCleaners.clear();
    }

    private void recalculateEndTime() {
        if (startDateTime != null && durationHours != null) {
            this.endDateTime = startDateTime.plusHours(durationHours);
        }
    }
}