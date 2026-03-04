ALTER TABLE orders
ADD COLUMN customer_email   VARCHAR(50),
ADD COLUMN customer_name    VARCHAR(80);

UPDATE orders o
SET
    customer_email = 'missing-email',
    customer_name = 'missing customer name';

ALTER TABLE orders
ALTER COLUMN customer_email SET NOT NULL,
ALTER COLUMN customer_name SET NOT NULL;
