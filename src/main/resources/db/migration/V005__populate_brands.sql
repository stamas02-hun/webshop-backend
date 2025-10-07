INSERT INTO pictures (id, path) VALUES
    (1, '/app/uploads/brands/defaults/amd.png'),
    (2, '/app/uploads/brands/defaults/asus.png'),
    (3, '/app/uploads/brands/defaults/bequiet.png'),
    (4, '/app/uploads/brands/defaults/coolermaster.png'),
    (5, '/app/uploads/brands/defaults/corsair.png'),
    (6, '/app/uploads/brands/defaults/gigabyte.png'),
    (7, '/app/uploads/brands/defaults/intel.png'),
    (8, '/app/uploads/brands/defaults/kingston.png'),
    (9, '/app/uploads/brands/defaults/msi.png'),
    (10, '/app/uploads/defaults/brands/philips.png'),
    (11, '/app/uploads/defaults/brands/razer.png'),
    (12, '/app/uploads/defaults/brands/samsung.png'),
    (13, '/app/uploads/defaults/brands/sony.png'),
    (14, '/app/uploads/defaults/brands/steelseries.png'),
    (15, '/app/uploads/defaults/brands/logitech.png');

SELECT setval('pictures_id_seq', (SELECT MAX(id) FROM pictures));

INSERT INTO brands (id, name, picture_id) VALUES
    (1, 'AMD', 1),
    (2, 'ASUS', 2),
    (3, 'Be Quiet!', 3),
    (4, 'Cooler Master', 4),
    (5, 'Corsair', 5),
    (6, 'GIGABYTE', 6),
    (7, 'Intel', 7),
    (8, 'Kingston', 8),
    (9, 'MSI', 9),
    (10, 'Philips', 10),
    (11, 'Razer', 11),
    (12, 'SAMSUNG', 12),
    (13, 'SONY', 13),
    (14, 'Steelseries', 14),
    (15, 'Logitech', 15);

SELECT setval('brands_id_seq', (SELECT MAX(id) FROM brands));