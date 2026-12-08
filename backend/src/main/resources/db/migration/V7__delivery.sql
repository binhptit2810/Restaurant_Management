CREATE TABLE delivery_zones (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(40) NOT NULL,
    name VARCHAR(150) NOT NULL,
    delivery_fee BIGINT NOT NULL,
    min_order_amount BIGINT NOT NULL DEFAULT 0,
    estimated_minutes INT NOT NULL DEFAULT 30,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    CONSTRAINT uq_delivery_zones_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE deliveries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    delivery_zone_id BIGINT NOT NULL,
    assigned_driver_id BIGINT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_ASSIGNMENT',
    recipient_name VARCHAR(150) NOT NULL,
    recipient_phone VARCHAR(30) NOT NULL,
    delivery_address VARCHAR(500) NOT NULL,
    destination_lat DECIMAL(10, 7) NULL,
    destination_lng DECIMAL(10, 7) NULL,
    cod_amount BIGINT NOT NULL DEFAULT 0,
    cod_collected BOOLEAN NOT NULL DEFAULT FALSE,
    estimated_delivery_at DATETIME(3) NULL,
    started_at DATETIME(3) NULL,
    delivered_at DATETIME(3) NULL,
    failure_reason VARCHAR(500) NULL,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    CONSTRAINT uq_deliveries_order UNIQUE (order_id),
    CONSTRAINT fk_deliveries_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE RESTRICT,
    CONSTRAINT fk_deliveries_zone FOREIGN KEY (delivery_zone_id) REFERENCES delivery_zones (id) ON DELETE RESTRICT,
    CONSTRAINT fk_deliveries_driver FOREIGN KEY (assigned_driver_id) REFERENCES users (id) ON DELETE RESTRICT,
    INDEX idx_deliveries_status (status),
    INDEX idx_deliveries_driver_status (assigned_driver_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE delivery_locations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    delivery_id BIGINT NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    accuracy DECIMAL(8, 2) NULL,
    recorded_at DATETIME(3) NOT NULL,
    received_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    CONSTRAINT fk_delivery_locations_delivery FOREIGN KEY (delivery_id) REFERENCES deliveries (id) ON DELETE RESTRICT,
    INDEX idx_delivery_locations_delivery_recorded (delivery_id, recorded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
