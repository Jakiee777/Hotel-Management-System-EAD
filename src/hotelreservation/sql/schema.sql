DROP DATABASE IF EXISTS hotel_reservation_db;
CREATE DATABASE hotel_reservation_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hotel_reservation_db;

CREATE TABLE rooms (
    room_number      VARCHAR(10)     NOT NULL,
    room_type        VARCHAR(50)     NOT NULL,
    price_per_night  DECIMAL(10,2)   NOT NULL,
    status           VARCHAR(20)     NOT NULL DEFAULT 'Available',
    CONSTRAINT pk_rooms PRIMARY KEY (room_number),
    CONSTRAINT chk_room_price CHECK (price_per_night >= 0),
    CONSTRAINT chk_room_status CHECK (status IN ('Available', 'Booked', 'Maintenance'))
) ENGINE=InnoDB;


CREATE TABLE guests (
    guest_id     INT             NOT NULL AUTO_INCREMENT,
    first_name   VARCHAR(50)     NOT NULL,
    last_name    VARCHAR(50)     NOT NULL,
    email        VARCHAR(100)    NOT NULL,
    phone        VARCHAR(20)     NOT NULL,
    CONSTRAINT pk_guests PRIMARY KEY (guest_id),
    CONSTRAINT uq_guests_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE reservations (
    reservation_id   INT             NOT NULL AUTO_INCREMENT,
    guest_id         INT             NOT NULL,
    room_number      VARCHAR(10)     NOT NULL,
    check_in_date    DATE            NOT NULL,
    check_out_date   DATE            NOT NULL,
    total_amount     DECIMAL(10,2)   NOT NULL,
    status           VARCHAR(20)     NOT NULL DEFAULT 'Active',
    CONSTRAINT pk_reservations PRIMARY KEY (reservation_id),
    CONSTRAINT fk_reservations_guest FOREIGN KEY (guest_id)
        REFERENCES guests(guest_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_reservations_room FOREIGN KEY (room_number)
        REFERENCES rooms(room_number) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_reservation_dates CHECK (check_out_date > check_in_date),
    CONSTRAINT chk_reservation_status CHECK (status IN ('Active', 'Completed', 'Cancelled'))
) ENGINE=InnoDB;

CREATE INDEX idx_reservations_guest ON reservations(guest_id);
CREATE INDEX idx_reservations_room ON reservations(room_number);
CREATE INDEX idx_reservations_status ON reservations(status);

CREATE TABLE staff (
    staff_id       INT             NOT NULL AUTO_INCREMENT,
    username       VARCHAR(50)     NOT NULL,
    password_hash  CHAR(64)        NOT NULL,
    full_name      VARCHAR(100)    NOT NULL,
    role           VARCHAR(20)     NOT NULL DEFAULT 'Staff',
    CONSTRAINT pk_staff PRIMARY KEY (staff_id),
    CONSTRAINT uq_staff_username UNIQUE (username),
    CONSTRAINT chk_staff_role CHECK (role IN ('Admin', 'Staff'))
) ENGINE=InnoDB;

INSERT INTO rooms (room_number, room_type, price_per_night, status) VALUES
('101', 'Single',  75.00,  'Available'),
('102', 'Double', 110.00,  'Available'),
('103', 'Suite',  220.00,  'Available'),
('104', 'Deluxe', 165.00,  'Available'),
('105', 'Single',  75.00,  'Maintenance');

INSERT INTO guests (first_name, last_name, email, phone) VALUES
('Nimal', 'Perera', 'nimal.perera@example.com', '0771234567'),
('Ayesha', 'Fernando', 'ayesha.fernando@example.com', '0779876543');

-- Default login: username 'admin', password 'admin123'
-- (SHA-256 hash below corresponds to 'admin123' - change this password
-- after first login by updating the hash via PasswordUtils.hash(...)).
INSERT INTO staff (username, password_hash, full_name, role) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'System Administrator', 'Admin');
