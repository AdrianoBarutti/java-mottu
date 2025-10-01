INSERT INTO users (username, password, role_id, enabled)
VALUES ('admin', '$2a$10$Dow1jG8H6kFz8eW5y5Z7UuJ8hZ9K1J8Y9Z8K1J8Y9Z8K1J8Y9Z8K1', (SELECT id FROM roles WHERE name = 'ADMIN'), TRUE);