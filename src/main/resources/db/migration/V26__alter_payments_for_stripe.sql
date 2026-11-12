ALTER TABLE payments
    ADD currency VARCHAR(255);

ALTER TABLE payments
    ADD failure_code VARCHAR(255);

ALTER TABLE payments
    ADD failure_message VARCHAR(255);

ALTER TABLE payments
    ADD provider_payment_id VARCHAR(255);

ALTER TABLE payments
    ADD updated_at TIMESTAMP(6) WITHOUT TIME ZONE;

ALTER TABLE payments
DROP
COLUMN transaction_id;

ALTER TABLE payments
ALTER
COLUMN amount TYPE DECIMAL USING (amount::DECIMAL);

ALTER TABLE payments
    ALTER COLUMN amount DROP NOT NULL;

ALTER TABLE payments
    ALTER COLUMN created_at DROP NOT NULL;

ALTER TABLE payments
    ALTER COLUMN order_id DROP NOT NULL;

ALTER TABLE payments
ALTER
COLUMN status TYPE VARCHAR(255) USING (status::VARCHAR(255));

ALTER TABLE payments
    ALTER COLUMN status DROP NOT NULL;