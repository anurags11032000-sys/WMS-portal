CREATE TABLE IF NOT EXISTS app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(190) NOT NULL,
    name VARCHAR(120) NOT NULL,
    picture_url VARCHAR(512),
    provider VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_users_email (email)
);

CREATE TABLE IF NOT EXISTS inventory_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sku VARCHAR(64) NOT NULL,
    name VARCHAR(120) NOT NULL,
    quantity INT NOT NULL,
    location_code VARCHAR(64),
    PRIMARY KEY (id),
    UNIQUE KEY uk_inventory_items_sku (sku)
);

CREATE TABLE IF NOT EXISTS warehouses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    address VARCHAR(255),
    capacity INT,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS customer_orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_number VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_customer_orders_order_number (order_number)
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sku VARCHAR(64) NOT NULL,
    quantity INT NOT NULL,
    order_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_order_items_order_id (order_id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES customer_orders (id)
);

CREATE TABLE IF NOT EXISTS shipments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tracking_number VARCHAR(64) NOT NULL,
    carrier VARCHAR(64),
    status VARCHAR(32) NOT NULL,
    order_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_shipments_tracking_number (tracking_number),
    KEY idx_shipments_order_id (order_id),
    CONSTRAINT fk_shipments_order FOREIGN KEY (order_id) REFERENCES customer_orders (id)
);
