ALTER TABLE payments
DROP CONSTRAINT payments_order_id_key;

CREATE UNIQUE INDEX payments_order_success_unique
ON payments(order_id)
WHERE status = 'SUCCESSFUL';