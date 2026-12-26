CREATE DATABASE IF NOT EXISTS smartcurb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smartcurb;

-- 1. DeliveryCompany
CREATE TABLE delivery_companies (
    company_id      VARCHAR(50)   NOT NULL,
    name            VARCHAR(150)  NOT NULL,
    peak_cap_ratio  DECIMAL(5, 4) NOT NULL DEFAULT 0.4000,
    PRIMARY KEY (company_id),
    CONSTRAINT chk_company_peak_cap CHECK (peak_cap_ratio >= 0 AND peak_cap_ratio <= 1)
) ENGINE=InnoDB;

-- 2. TrafficPlanner (optional FK referenced by Zone)
CREATE TABLE traffic_planners (
    planner_id  VARCHAR(50)  NOT NULL,
    name        VARCHAR(150) NOT NULL,
    PRIMARY KEY (planner_id)
) ENGINE=InnoDB;

-- 3. Street (composition parent of Zone)
CREATE TABLE streets (
    street_id    VARCHAR(50)  NOT NULL,
    street_name  VARCHAR(150) NOT NULL,
    district     VARCHAR(100) NOT NULL,
    PRIMARY KEY (street_id),
    UNIQUE KEY uk_streets_name (street_name)
) ENGINE=InnoDB;

-- 4. Driver (DeliveryCompany 1 -> 0..* Driver)
CREATE TABLE drivers (
    driver_id   VARCHAR(50)  NOT NULL,
    company_id  VARCHAR(50)  NOT NULL,
    license_no  VARCHAR(50)  NOT NULL,
    name        VARCHAR(150) NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (driver_id),
    UNIQUE KEY uk_drivers_license (license_no),
    KEY idx_drivers_company_status (company_id, status),
    CONSTRAINT fk_drivers_company
        FOREIGN KEY (company_id) REFERENCES delivery_companies (company_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. Vehicle (DeliveryCompany 1 -> 0..* Vehicle; Driver 1 -> 0..* Vehicle, optional assignment)
CREATE TABLE vehicles (
    vehicle_id     VARCHAR(50)  NOT NULL,
    company_id     VARCHAR(50)  NOT NULL,
    driver_id      VARCHAR(50)  NULL,
    license_plate  VARCHAR(30)  NOT NULL,
    length_meters  DOUBLE       NOT NULL,
    vehicle_type   VARCHAR(50)  NOT NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (vehicle_id),
    UNIQUE KEY uk_vehicles_plate (license_plate),
    KEY idx_vehicles_company_status (company_id, status),
    KEY idx_vehicles_driver (driver_id),
    CONSTRAINT chk_vehicle_length CHECK (length_meters > 0),
    CONSTRAINT fk_vehicles_company
        FOREIGN KEY (company_id) REFERENCES delivery_companies (company_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_vehicles_driver
        FOREIGN KEY (driver_id) REFERENCES drivers (driver_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Zone (Street ◆-> 0..* Zone; TrafficPlanner 1 -> 0..* Zone)
CREATE TABLE zones (
    zone_id              VARCHAR(50)    NOT NULL,
    street_id            VARCHAR(50)    NOT NULL,
    planner_id           VARCHAR(50)    NULL,
    zone_number          VARCHAR(30)    NOT NULL,
    location             VARCHAR(255)   NOT NULL,
    zone_type            VARCHAR(50)    NOT NULL,
    total_length_meters  DOUBLE         NOT NULL,
    free_meters          DOUBLE         NOT NULL,
    hourly_rate          DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status               VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE',
    PRIMARY KEY (zone_id),
    UNIQUE KEY uk_zones_street_number (street_id, zone_number),
    KEY idx_zones_location_status (location, status, free_meters),
    CONSTRAINT chk_zone_lengths CHECK (
        total_length_meters > 0 AND free_meters >= 0 AND free_meters <= total_length_meters
    ),
    CONSTRAINT chk_zone_rate CHECK (hourly_rate >= 0),
    CONSTRAINT fk_zones_street
        FOREIGN KEY (street_id) REFERENCES streets (street_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_zones_planner
        FOREIGN KEY (planner_id) REFERENCES traffic_planners (planner_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 7. RecurringSchedule (U10)
CREATE TABLE recurring_schedules (
    schedule_id    VARCHAR(50) NOT NULL,
    company_id     VARCHAR(50) NOT NULL,
    driver_id      VARCHAR(50) NOT NULL,
    vehicle_id     VARCHAR(50) NOT NULL,
    zone_id        VARCHAR(50) NOT NULL,
    start_time     TIME        NOT NULL,
    duration_mins  INT         NOT NULL,
    start_date     DATE        NOT NULL,
    end_date       DATE        NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (schedule_id),
    KEY idx_schedules_company (company_id, status),
    KEY idx_schedules_zone (zone_id),
    CONSTRAINT chk_schedule_duration CHECK (duration_mins > 0),
    CONSTRAINT chk_schedule_dates CHECK (end_date >= start_date),
    CONSTRAINT fk_schedules_company
        FOREIGN KEY (company_id) REFERENCES delivery_companies (company_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_schedules_driver
        FOREIGN KEY (driver_id) REFERENCES drivers (driver_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_schedules_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES vehicles (vehicle_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_schedules_zone
        FOREIGN KEY (zone_id) REFERENCES zones (zone_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 8. Normalized repeatDays: List<String> for RecurringSchedule (1NF)
CREATE TABLE recurring_schedule_days (
    schedule_id  VARCHAR(50) NOT NULL,
    day_of_week  VARCHAR(15) NOT NULL,
    PRIMARY KEY (schedule_id, day_of_week),
    CONSTRAINT fk_schedule_days_schedule
        FOREIGN KEY (schedule_id) REFERENCES recurring_schedules (schedule_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- 9. Booking (U09 one-off where schedule_id IS NULL; U10 occurrences where schedule_id IS NOT NULL)
CREATE TABLE bookings (
    booking_id         VARCHAR(50)    NOT NULL,
    schedule_id        VARCHAR(50)    NULL,
    driver_id          VARCHAR(50)    NOT NULL,
    vehicle_id         VARCHAR(50)    NOT NULL,
    zone_id            VARCHAR(50)    NOT NULL,
    start_time         DATETIME       NOT NULL,
    duration_mins      INT            NOT NULL,
    grace_period_mins  INT            NOT NULL DEFAULT 5,
    fee                DECIMAL(10, 2) NOT NULL,
    status             VARCHAR(20)    NOT NULL DEFAULT 'CONFIRMED',
    PRIMARY KEY (booking_id),
    KEY idx_bookings_zone_start_status (zone_id, start_time, status),
    KEY idx_bookings_driver_start (driver_id, start_time, status),
    KEY idx_bookings_vehicle_start (vehicle_id, start_time, status),
    KEY idx_bookings_schedule (schedule_id),
    CONSTRAINT chk_booking_duration CHECK (duration_mins > 0),
    CONSTRAINT chk_booking_grace CHECK (grace_period_mins >= 0),
    CONSTRAINT chk_booking_fee CHECK (fee >= 0),
    CONSTRAINT fk_bookings_schedule
        FOREIGN KEY (schedule_id) REFERENCES recurring_schedules (schedule_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_bookings_driver
        FOREIGN KEY (driver_id) REFERENCES drivers (driver_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES vehicles (vehicle_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_zone
        FOREIGN KEY (zone_id) REFERENCES zones (zone_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;