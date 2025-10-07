CREATE TABLE roles
(
    id      INTEGER PRIMARY KEY,
    name    VARCHAR(11)
);

INSERT INTO roles
VALUES (1, 'ROLE_USER');
INSERT INTO roles
VALUES (2, 'ROLE_WORKER');
INSERT INTO roles
VALUES (3, 'ROLE_ADMIN');

CREATE TABLE users
(
    id       SERIAL PRIMARY KEY,
    email    VARCHAR(50) UNIQUE,
    password VARCHAR(200),
    username VARCHAR(20) NOT NULL UNIQUE
);

INSERT INTO users (email, password, username)
VALUES
    ('admin@mail.com', '$2a$10$.3vbqRfEzMIuBlItQ.XUde7tzroVti3P0LC9F3FHBWarTGThuZ.Sa', 'admin'),
    ('worker@mail.com', '$2a$10$zmtgCpQcL8Lzp9p0fyQGWOTS.YA9JddFOnJFF6clX9X8kvruv6tku', 'worker');

CREATE TABLE users_roles
(
    user_id BIGINT  NOT NULL,
    role_id INTEGER NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (role_id) REFERENCES roles (id)
);

INSERT INTO users_roles
VALUES
    (1, 2),
    (1, 3),
    (2, 2);