INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('Andrés', 'Guzmán', 'andres.guzman@example.com', '555-0101', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('María', 'López', 'maria.lopez@example.com', '555-0102', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('Carlos', 'Pérez', 'carlos.perez@example.com', '555-0103', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('Ana', 'Gómez', 'ana.gomez@example.com', '555-0104', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('John', 'Doe', 'john.doe@example.com', '555-0105', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('Jane', 'Roe', 'jane.roe@example.com', '555-0106', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('Laura', 'Martínez', 'laura.martinez@example.com', '555-0107', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('David', 'Fernández', 'david.fernandez@example.com', '555-0108', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('Sofía', 'Ramírez', 'sofia.ramirez@example.com', '555-0109', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO customers (name, lastname, email, phone, created_at, updated_at) VALUES ('Diego', 'Torres', 'diego.torres@example.com', '555-0110', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Usuarios iniciales (passwords: admin123, user123, Olger2026@)
INSERT INTO users (name, email, password, created_at, updated_at) VALUES ('Admin User', 'admin@example.com', '$2a$10$sJyRAQA64B9tvbhW6Zh.iOQL3/ARy.KMw.SkinZRmerVGNJfhVlci', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO users (name, email, password, created_at, updated_at) VALUES ('Standard User', 'user@example.com', '$2a$10$9RR4uC76Dy5fkAKAiUcV6OOG7oOgWpa5ir16WUBRouN4VVGERZbsu', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO users (name, email, password, created_at, updated_at) VALUES ('Olger', 'olgerec2012@gmail.com', '$2a$10$SLEo8lLtJuj3V1PdTFxTXOYRwXJSSZJrPstdFiaag5Ymu2gombsB6', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Roles de usuarios
INSERT INTO user_roles (user_id, role) VALUES (1, 'ROLE_ADMIN');
INSERT INTO user_roles (user_id, role) VALUES (1, 'ROLE_USER');
INSERT INTO user_roles (user_id, role) VALUES (2, 'ROLE_USER');
INSERT INTO user_roles (user_id, role) VALUES (3, 'ROLE_ADMIN');
INSERT INTO user_roles (user_id, role) VALUES (3, 'ROLE_USER');
