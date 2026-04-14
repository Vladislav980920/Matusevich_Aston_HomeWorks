
\c userdb;

CREATE TABLE IF NOT EXISTS users (
                                     id BIGSERIAL PRIMARY KEY,
                                     name VARCHAR(100) NOT NULL,
                                     email VARCHAR(150) NOT NULL UNIQUE,
                                     age INTEGER,
                                     created_at TIMESTAMP NOT NULL
);


CREATE INDEX IF NOT EXISTS idx_users_name ON users(name);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_age ON users(age);
CREATE INDEX IF NOT EXISTS idx_users_created_at ON users(created_at);


INSERT INTO users (name, email, age, created_at) VALUES
                                                     ('Иван Петров', 'ivan@example.com', 25, NOW()),
                                                     ('Мария Сидорова', 'maria@example.com', 30, NOW()),
                                                     ('Алексей Иванов', 'alexey@example.com', 35, NOW()),
                                                     ('Елена Смирнова', 'elena@example.com', 28, NOW()),
                                                     ('Дмитрий Козлов', 'dmitry@example.com', 22, NOW())
ON CONFLICT (email) DO NOTHING;


SELECT COUNT(*) as total_users FROM users;


SELECT
    COUNT(*) as total,
    AVG(age) as average_age,
    MIN(age) as min_age,
    MAX(age) as max_age,
    COUNT(CASE WHEN age >= 18 THEN 1 END) as adults,
    COUNT(CASE WHEN age < 18 THEN 1 END) as children
FROM users;