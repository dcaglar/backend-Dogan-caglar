CREATE TABLE delivery (
    id UUID PRIMARY KEY NOT NULL,
    vehicle_id VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    finished_at TIMESTAMP WITH TIME ZONE,
    invoice_id UUID,
    CONSTRAINT uk_delivery_vehicle_started UNIQUE (vehicle_id, started_at)
);
