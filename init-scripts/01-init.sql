CREATE TABLE IF NOT EXISTS users (
                                     id BIGSERIAL PRIMARY KEY,
                                     name VARCHAR(100) NOT NULL,
                                     email VARCHAR(150) NOT NULL UNIQUE,
                                     age INTEGER,
                                     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_name ON users(name);
CREATE INDEX IF NOT EXISTS idx_users_age ON users(age);
CREATE INDEX IF NOT EXISTS idx_users_created_at ON users(created_at);

COMMENT ON TABLE users IS 'Таблица пользователей системы';
COMMENT ON COLUMN users.id IS 'Уникальный идентификатор';
COMMENT ON COLUMN users.name IS 'Имя пользователя';
COMMENT ON COLUMN users.email IS 'Email пользователя (уникальный)';
COMMENT ON COLUMN users.age IS 'Возраст пользователя';
COMMENT ON COLUMN users.created_at IS 'Дата и время создания';

INSERT INTO users (name, email, age, created_at)
SELECT 'Иван Петров', 'ivan@example.com', 25, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'ivan@example.com');

INSERT INTO users (name, email, age, created_at)
SELECT 'Мария Сидорова', 'maria@example.com', 30, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'maria@example.com');

INSERT INTO users (name, email, age, created_at)
SELECT 'Алексей Иванов', 'alexey@example.com', 35, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'alexey@example.com');

INSERT INTO users (name, email, age, created_at)
SELECT 'Елена Смирнова', 'elena@example.com', 28, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'elena@example.com');

INSERT INTO users (name, email, age, created_at)
SELECT 'Дмитрий Козлов', 'dmitry@example.com', 22, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'dmitry@example.com');

CREATE TABLE IF NOT EXISTS kafka_topics (
                                            id BIGSERIAL PRIMARY KEY,
                                            topic_name VARCHAR(100) NOT NULL UNIQUE,
                                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                            description TEXT
);

INSERT INTO kafka_topics (topic_name, description, created_at)
SELECT 'user-events', 'Топик для событий пользователей (создание, удаление)', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM kafka_topics WHERE topic_name = 'user-events');

CREATE OR REPLACE VIEW user_statistics AS
SELECT
    COUNT(*) AS total_users,
    COUNT(CASE WHEN age IS NOT NULL THEN 1 END) AS users_with_age,
    ROUND(COALESCE(AVG(age), 0)::numeric, 2) AS average_age,
    MIN(age) AS min_age,
    MAX(age) AS max_age,
    COUNT(CASE WHEN age >= 18 THEN 1 END) AS adult_users,
    COUNT(CASE WHEN age < 18 AND age IS NOT NULL THEN 1 END) AS underage_users,
    COUNT(CASE WHEN age IS NULL THEN 1 END) AS users_without_age
FROM users;

DO $$
    DECLARE
        user_count INTEGER;
    BEGIN
        SELECT COUNT(*) INTO user_count FROM users;
        RAISE NOTICE '============================================';
        RAISE NOTICE 'Database initialization completed!';
        RAISE NOTICE 'Users table created with % user(s).', user_count;
        RAISE NOTICE '============================================';
    END $$;