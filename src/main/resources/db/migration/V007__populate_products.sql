INSERT INTO products (id, category_id, brand_id, name, description, price, discount)
VALUES
    (1, 1, 6, 'B850 Gaming WiFi6', 'Description of B850', 150, 0),
    (2, 1, 2, 'TUF Gaming B650-PLUS WiFi', 'Description of TUF B650', 170, 5),
    (3, 1, 2, 'TUF Gaming B860-PLUS', 'Description of B860', 175, 0),

    (4, 2, 1, 'Ryzen 7 9800X3D 4.7GHz', 'Description of Ryzen 7 9800X3D', 300, 0),
    (5, 2, 7, 'Core i7 14700k', 'Description of Core i7 14700k', 270, 0),

    (6, 3, 3, 'Silent Loop 3 360mm', 'Description of Silent Loop 3 360mm', 180, 0),

    (7, 4, 4, 'Hyper 212 Black X Duo', 'Description of Hyper 212 Black X Duo', 70, 0);

SELECT setval('products_id_seq', (SELECT MAX(id) FROM products));

INSERT INTO pictures (id, path)
VALUES
    (16, '/app/uploads/defaults/products/gigabyte-b850.png'),
    (17, '/app/uploads/defaults/products/asus-b650.png'),
    (18, '/app/uploads/defaults/products/asus-b860.png'),
    (19, '/app/uploads/defaults/products/ryzen7-9800.png'),
    (20, '/app/uploads/defaults/products/i7-14700k.png'),
    (21, '/app/uploads/defaults/products/silent-loop.png'),
    (22, '/app/uploads/defaults/products/silent-loop-2.png'),
    (23, '/app/uploads/defaults/products/silent-loop-3.png'),
    (24, '/app/uploads/defaults/products/hyper-212.png');

SELECT setval('pictures_id_seq', (SELECT MAX(id) FROM pictures));

INSERT INTO products_pictures (product_id, picture_id)
VALUES
    (1, 16),
    (2, 17),
    (3, 18),
    (4, 19),
    (5, 20),
    (6, 21),
    (6, 22),
    (6, 23),
    (7, 24);