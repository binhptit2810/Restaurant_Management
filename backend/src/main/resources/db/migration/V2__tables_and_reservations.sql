CREATE TABLE restaurant_tables (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    capacity INT NOT NULL,
    floor_area VARCHAR(50) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    CONSTRAINT uq_restaurant_tables_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE dining_sessions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    restaurant_table_id BIGINT NOT NULL,
    session_code VARCHAR(40) NOT NULL,
    opened_by BIGINT NOT NULL,
    closed_by BIGINT NULL,
    guest_count INT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    opened_at DATETIME(3) NOT NULL,
    closed_at DATETIME(3) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    CONSTRAINT uq_dining_sessions_code UNIQUE (session_code),
    CONSTRAINT fk_dining_sessions_table FOREIGN KEY (restaurant_table_id) REFERENCES restaurant_tables (id) ON DELETE RESTRICT,
    CONSTRAINT fk_dining_sessions_opened_by FOREIGN KEY (opened_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_dining_sessions_closed_by FOREIGN KEY (closed_by) REFERENCES users (id) ON DELETE RESTRICT,
    INDEX idx_dining_sessions_table_status (restaurant_table_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE reservations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    restaurant_table_id BIGINT NOT NULL,
    customer_id BIGINT NULL,
    customer_name VARCHAR(150) NOT NULL,
    customer_phone VARCHAR(30) NOT NULL,
    party_size INT NOT NULL,
    reserved_at DATETIME(3) NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 90,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    note VARCHAR(500) NULL,
    confirmed_by BIGINT NULL,
    confirmed_at DATETIME(3) NULL,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    CONSTRAINT fk_reservations_table FOREIGN KEY (restaurant_table_id) REFERENCES restaurant_tables (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reservations_customer FOREIGN KEY (customer_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reservations_confirmed_by FOREIGN KEY (confirmed_by) REFERENCES users (id) ON DELETE RESTRICT,
    INDEX idx_reservations_table_reserved_at (restaurant_table_id, reserved_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
