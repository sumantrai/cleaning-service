-- ============================================================
-- V1: Initial Schema for Cleaning Service Booking System
-- ============================================================

-- =========================
-- VEHICLES
-- =========================
CREATE TABLE vehicles (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    license_plate   VARCHAR(20) NOT NULL UNIQUE,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =========================
-- CLEANERS
-- =========================
CREATE TABLE cleaners (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    phone       VARCHAR(30),

    vehicle_id  BIGINT NOT NULL
        REFERENCES vehicles(id),

    active      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =========================
-- BOOKINGS  ✅ FIXED
-- =========================
CREATE TABLE bookings (
    id                  BIGSERIAL PRIMARY KEY,

    start_date_time     TIMESTAMP NOT NULL,
    duration_hours      INT NOT NULL CHECK (duration_hours IN (2, 4)),
    end_date_time       TIMESTAMP NOT NULL,

    required_cleaners   INT NOT NULL CHECK (required_cleaners BETWEEN 1 AND 3),

    -- ✅ REQUIRED (because Booking has @ManyToOne Vehicle)
    vehicle_id          BIGINT NOT NULL
        REFERENCES vehicles(id),

    customer_name       VARCHAR(200) NOT NULL,
    customer_email      VARCHAR(255) NOT NULL,
    customer_phone      VARCHAR(30),
    address             TEXT NOT NULL,

    status              VARCHAR(30) NOT NULL DEFAULT 'CONFIRMED',
    notes               TEXT,

    -- ✅ REQUIRED for @Version
    version             BIGINT NOT NULL DEFAULT 0,

    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =========================
-- BOOKING ↔ CLEANERS
-- =========================
CREATE TABLE booking_cleaners (
    id          BIGSERIAL PRIMARY KEY,

    booking_id  BIGINT NOT NULL
        REFERENCES bookings(id) ON DELETE CASCADE,

    cleaner_id  BIGINT NOT NULL
        REFERENCES cleaners(id),

    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),

    UNIQUE (booking_id, cleaner_id)
);

-- ============================================================
-- INDEXES (Performance critical)
-- ============================================================

CREATE INDEX idx_bookings_start_date
ON bookings (DATE(start_date_time));

CREATE INDEX idx_bookings_time_range
ON bookings (start_date_time, end_date_time);

CREATE INDEX idx_bookings_status
ON bookings (status);

CREATE INDEX idx_bookings_date_status
ON bookings (DATE(start_date_time), status);

CREATE INDEX idx_booking_cleaners_cleaner
ON booking_cleaners (cleaner_id);

CREATE INDEX idx_booking_cleaners_booking
ON booking_cleaners (booking_id);

CREATE INDEX idx_cleaners_vehicle
ON cleaners (vehicle_id);

CREATE INDEX idx_cleaners_active
ON cleaners (active);