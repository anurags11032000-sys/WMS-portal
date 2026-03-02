ALTER TABLE app_users ADD COLUMN password_hash VARCHAR(255);

UPDATE app_users SET role = 'STAFF' WHERE role = 'OPERATOR';

ALTER TABLE warehouses ADD COLUMN occupied_capacity INT NOT NULL DEFAULT 0;

ALTER TABLE customer_orders ADD COLUMN order_type VARCHAR(20) NOT NULL DEFAULT 'INBOUND';
ALTER TABLE customer_orders ADD COLUMN manager_remarks VARCHAR(500);
ALTER TABLE customer_orders ADD COLUMN delivery_address VARCHAR(255);
ALTER TABLE customer_orders ADD COLUMN warehouse_id BIGINT;
ALTER TABLE customer_orders ADD CONSTRAINT fk_customer_orders_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses (id);

ALTER TABLE shipments ADD COLUMN delivery_address VARCHAR(255);
ALTER TABLE shipments ADD COLUMN driver_name VARCHAR(120);
ALTER TABLE shipments ADD COLUMN current_latitude DOUBLE;
ALTER TABLE shipments ADD COLUMN current_longitude DOUBLE;
ALTER TABLE shipments ADD COLUMN cancelled_at TIMESTAMP NULL;
