ALTER TABLE payments
ADD COLUMN amount DECIMAL(10,2);

UPDATE payments p
SET amount = o.total_price
FROM orders o
WHERE p.order_id = o.id;

ALTER TABLE payments
ALTER COLUMN amount SET NOT NULL;