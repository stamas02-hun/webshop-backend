ALTER TABLE orders
ALTER COLUMN created_at TYPE timestamptz USING created_at AT TIME ZONE 'Europe/Budapest';

ALTER TABLE orders
ALTER COLUMN completed_at TYPE timestamptz USING completed_at AT TIME ZONE 'Europe/Budapest';

ALTER TABLE orders
ALTER COLUMN paid_at TYPE timestamptz USING paid_at AT TIME ZONE 'Europe/Budapest';

ALTER TABLE discounts
ALTER COLUMN start_time TYPE timestamptz USING start_time AT TIME ZONE 'Europe/Budapest';

ALTER TABLE discounts
ALTER COLUMN end_time TYPE timestamptz USING end_time AT TIME ZONE 'Europe/Budapest';
