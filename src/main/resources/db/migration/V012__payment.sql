CREATE TABLE payments (
    id                  UUID PRIMARY KEY,
    order_id            BIGINT NOT NULL UNIQUE,
    status              VARCHAR NOT NULL,
    transaction_id      VARCHAR UNIQUE,
    created_at          TIMESTAMP NOT NULL,
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id)
)