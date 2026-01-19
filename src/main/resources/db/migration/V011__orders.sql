CREATE TABLE orders
(
    id              SERIAL PRIMARY KEY,
    user_id         BIGINT,
    created_at      TIMESTAMP NOT NULL DEFAULT now(),
    completed_at    TIMESTAMP DEFAULT NULL,
    state           VARCHAR NOT NULL,
    address_id      BIGINT NOT NULL,
    total_price     DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (address_id) REFERENCES addresses(id),
    CHECK (state IN ('AWAITING_PAYMENT', 'PAID', 'CANCELLED', 'SHIPPED'))
);

CREATE TABLE ordered_items
(
    order_id        BIGINT NOT NULL,
    product_id      BIGINT NOT NULL,
    quantity        SMALLINT NOT NULL,
    current_price   DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_id, product_id),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);