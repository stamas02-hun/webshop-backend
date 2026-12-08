SELECT setval('pictures_id_seq', (SELECT MAX(id) FROM pictures));
