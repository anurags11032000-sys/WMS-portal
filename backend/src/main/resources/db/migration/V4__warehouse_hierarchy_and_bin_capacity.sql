CREATE TABLE zones (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    warehouse_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(190),
    updated_by VARCHAR(190),
    PRIMARY KEY (id),
    KEY idx_zones_warehouse_id (warehouse_id),
    CONSTRAINT fk_zones_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses (id)
);

CREATE TABLE racks (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    zone_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(190),
    updated_by VARCHAR(190),
    PRIMARY KEY (id),
    KEY idx_racks_zone_id (zone_id),
    CONSTRAINT fk_racks_zone FOREIGN KEY (zone_id) REFERENCES zones (id)
);

CREATE TABLE bins (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(120) NOT NULL,
    capacity INT NOT NULL,
    occupied_capacity INT NOT NULL DEFAULT 0,
    rack_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(190),
    updated_by VARCHAR(190),
    PRIMARY KEY (id),
    UNIQUE KEY uk_bins_code (code),
    KEY idx_bins_rack_id (rack_id),
    CONSTRAINT fk_bins_rack FOREIGN KEY (rack_id) REFERENCES racks (id)
);

ALTER TABLE customer_orders ADD COLUMN bin_id BIGINT;
ALTER TABLE customer_orders ADD CONSTRAINT fk_customer_orders_bin FOREIGN KEY (bin_id) REFERENCES bins (id);
