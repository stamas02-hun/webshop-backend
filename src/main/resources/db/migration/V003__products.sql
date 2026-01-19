CREATE TABLE categories
(
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    icon VARCHAR(255) NOT NULL,
    icon_import VARCHAR(255) NOT NULL
);

CREATE TABLE subcategories
(
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE categories_subcategories
(
    category_id SERIAL NOT NULL,
    subcategory_id SERIAL NOT NULL,
    PRIMARY KEY (category_id, subcategory_id),
    CONSTRAINT fk_cs_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE CASCADE,
    CONSTRAINT fk_cs_subcategory FOREIGN KEY (subcategory_id) REFERENCES subcategories (id) ON DELETE CASCADE
);

CREATE TABLE pictures
(
    id SERIAL PRIMARY KEY,
    path VARCHAR(255) NOT NULL
);

CREATE TABLE brands
(
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    picture_id SERIAL NOT NULL,
    CONSTRAINT fk_brand_picture FOREIGN KEY (picture_id) REFERENCES pictures(id)
);

CREATE TABLE products
(
    id SERIAL PRIMARY KEY,
    category_id SERIAL NOT NULL,
    brand_id SERIAL NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    discount INT NOT NULL,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES subcategories(id),
    CONSTRAINT fk_product_brand FOREIGN KEY (brand_id) REFERENCES brands(id)
);

CREATE TABLE products_pictures
(
    product_id SERIAL NOT NULL,
    picture_id SERIAL NOT NULL,
    PRIMARY KEY (product_id, picture_id),
    CONSTRAINT fk_pp_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_pp_picture FOREIGN KEY (picture_id) REFERENCES pictures(id) ON DELETE CASCADE
);