CREATE TABLE maintenance (
      id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
      vehicle_id BIGINT NOT NULL,
      type VARCHAR(255) NOT NULL,
      description VARCHAR(255),
      date DATE NOT NULL,
      km BIGINT NOT NULL,
      cost NUMERIC(10,2) NOT NULL,
      workshop VARCHAR(255),

      FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
);
