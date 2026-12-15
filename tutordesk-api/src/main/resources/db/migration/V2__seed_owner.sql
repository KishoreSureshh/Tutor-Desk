INSERT INTO users (full_name, email, phone, password_hash, role, must_reset_password, is_active)
VALUES (
    'System Owner',
    'admin@tutordesk.com',
    '9999999999',
    '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', -- BCrypt for "Admin@123"
    'OWNER',
    FALSE,
    TRUE
);