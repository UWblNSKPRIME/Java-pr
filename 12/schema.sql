CREATE TABLE IF NOT EXISTS clothes (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(32) NOT NULL,
    name VARCHAR(255) NOT NULL,
    size VARCHAR(8) NOT NULL,
    price DOUBLE PRECISION NOT NULL,
    color VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 1,
    length DOUBLE PRECISION,
    long_sleeve BOOLEAN,
    denim_density INTEGER,
    collar_size DOUBLE PRECISION
);
