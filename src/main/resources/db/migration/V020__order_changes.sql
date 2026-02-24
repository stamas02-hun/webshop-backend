ALTER TABLE orders
ADD COLUMN address_postal_code      INTEGER,
ADD COLUMN address_county           VARCHAR(255),
ADD COLUMN address_city             VARCHAR(255),
ADD COLUMN address_street           VARCHAR(255),
ADD COLUMN address_house_number     INTEGER,
ADD COLUMN additional_info          VARCHAR(255);

UPDATE orders o
SET
    address_postal_code = a.postal_code,
    address_county = a.county,
    address_city = a.city,
    address_street = a.street,
    address_house_number = a.house_number,
    additional_info = a.additional_info
FROM addresses a
WHERE o.address_id = a.id;

ALTER TABLE orders
DROP CONSTRAINT orders_address_id_fkey;

ALTER TABLE orders
DROP COLUMN address_id;

ALTER TABLE orders
ALTER COLUMN address_postal_code SET NOT NULL,
ALTER COLUMN address_county SET NOT NULL,
ALTER COLUMN address_city SET NOT NULL,
ALTER COLUMN address_street SET NOT NULL,
ALTER COLUMN address_house_number SET NOT NULL,
ALTER COLUMN additional_info SET NOT NULL;