CREATE TABLE addresses
(
    id                  SERIAL PRIMARY KEY,
    county             VARCHAR(50) NOT NULL,
    postal_code         INT NOT NULL,
    city                VARCHAR(50) NOT NULL,
    street              VARCHAR(50) NOT NULL,
    house_number        INT NOT NULL,
    additional_info     VARCHAR(50)
);

CREATE TABLE users_addresses
(
    user_id BIGINT NOT NULL,
    address_id  BIGINT NOT NULL,
    PRIMARY KEY (user_id, address_id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (address_id) REFERENCES addresses (id)
);

