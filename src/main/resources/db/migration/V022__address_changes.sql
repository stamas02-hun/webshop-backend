ALTER TABLE orders
ALTER COLUMN address_postal_code TYPE VARCHAR(20)
USING address_postal_code::text;

ALTER TABLE orders
ALTER COLUMN address_house_number TYPE VARCHAR(20)
USING address_house_number::text;


ALTER TABLE orders
ADD COLUMN customer_phone_number VARCHAR (21);

UPDATE orders
SET customer_phone_number = '-'
WHERE customer_phone_number IS NULL;

ALTER TABLE orders
ALTER COLUMN customer_phone_number SET NOT NULL;


ALTER TABLE addresses
ALTER COLUMN postal_code TYPE VARCHAR(20)
USING postal_code::text;

ALTER TABLE addresses
ALTER COLUMN house_number TYPE VARCHAR(20)
USING house_number::text;