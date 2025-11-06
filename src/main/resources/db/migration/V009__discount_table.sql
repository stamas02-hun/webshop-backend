ALTER TABLE products DROP COLUMN discount;

CREATE TABLE discounts
(
    id SERIAL PRIMARY KEY,
    value NUMERIC(3, 1) NOT NULL,
    applies_to VARCHAR NOT NULL,
    target INT NOT NULL,
    start_time TIMESTAMP NOT NULL DEFAULT NOW(),
    end_time TIMESTAMP NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);