CREATE TABLE service_rules (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    type VARCHAR(255) NOT NULL,
    interval_km BIGINT,
    interval_months BIGINT,

    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,

    CONSTRAINT chk_service_rule_interval CHECK (
    (interval_km IS NOT NULL AND interval_km > 0)
    OR
    (interval_months IS NOT NULL AND interval_months > 0)
    ),

    CONSTRAINT uk_service_rule_vehicle_type UNIQUE (vehicle_id, type)
);