INSERT INTO categories (id, name, icon, icon_import) VALUES
    (1, 'PC Parts', 'computer', 'faComputer'),
    (2, 'PC Peripherals', 'gamepad', 'faGamepad'),
    (3, 'TVs, Monitors, Projectors', 'display', 'faDisplay'),
    (4, 'Multimedia', 'music', 'faMusic');

INSERT INTO subcategories (id, name) VALUES
    (1, 'Motherboard'),
    (2, 'CPU'),
    (3, 'CPU Watercooler'),
    (4, 'CPU Aircooler'),
    (5, 'CPU Cooler Accessories'),
    (6, 'HDD'),
    (7, 'SSD'),
    (8, 'RAM'),
    (9, 'GPU'),
    (10, 'Case'),
    (11, 'Case Fan'),
    (12, 'Power Supply'),

    (13, 'Headset'),
    (14, 'Keyboard'),
    (15, 'Mouse'),
    (16, 'Mousepad'),
    (17, 'Gamepad'),
    (18, 'Steering Wheel'),

    (19, 'TV'),
    (20, 'Monitor'),
    (21, 'Projector'),

    (22, 'Hi-Fi'),
    (23, 'Earphones');

INSERT INTO categories_subcategories (category_id, subcategory_id) VALUES
    (1, 1),
    (1, 2),
    (1, 3),
    (1, 4),
    (1, 5),
    (1, 6),
    (1, 7),
    (1, 8),
    (1, 9),
    (1, 10),
    (1, 11),
    (1, 12),

    (2, 13),
    (2, 14),
    (2, 15),
    (2, 16),
    (2, 17),
    (2, 18),

    (3, 19),
    (3, 20),
    (3, 21),

    (4, 22),
    (4, 23);


