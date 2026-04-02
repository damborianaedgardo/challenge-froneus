-- Create dinosaurs table if it doesn't exist
CREATE TABLE IF NOT EXISTS dinosaurs (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    species VARCHAR(255) NOT NULL,
    discovery_date TIMESTAMP NOT NULL,
    extinction_date TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL
);