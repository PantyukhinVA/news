CREATE SCHEMA IF NOT EXISTS news;

CREATE TABLE IF NOT EXISTS news.users (
                                          id BIGSERIAL PRIMARY KEY,
                                          username VARCHAR(50) NOT NULL UNIQUE,
                                          password VARCHAR(100) NOT NULL,
                                          email VARCHAR(100) NOT NULL UNIQUE,
                                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE OR REPLACE FUNCTION update_updated_at()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TABLE IF NOT EXISTS news.categories (
                                               id BIGSERIAL PRIMARY KEY,
                                               name VARCHAR(100) NOT NULL UNIQUE,
                                               description TEXT,
                                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS news.news (
                                         id BIGSERIAL PRIMARY KEY,
                                         title VARCHAR(255) NOT NULL,
                                         content TEXT NOT NULL,
                                         category_id BIGINT NOT NULL,
                                         author_id BIGINT NOT NULL,
                                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                         FOREIGN KEY (category_id) REFERENCES news.categories(id),
                                         FOREIGN KEY (author_id) REFERENCES news.users(id)
);

CREATE TABLE IF NOT EXISTS news.comments (
                                             id BIGSERIAL PRIMARY KEY,
                                             content TEXT NOT NULL,
                                             news_id BIGINT NOT NULL,
                                             author_id BIGINT NOT NULL,
                                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                             updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                             FOREIGN KEY (news_id) REFERENCES news.news(id),
                                             FOREIGN KEY (author_id) REFERENCES news.users(id)
);

-- Создаем триггеры для автоматического обновления updated_at
DO $$
    DECLARE
        t record;
    BEGIN
        FOR t IN
            SELECT table_schema, table_name
            FROM information_schema.tables
            WHERE table_schema = 'news'
              AND table_name IN ('users', 'categories', 'news', 'comments')
            LOOP
                EXECUTE format('CREATE TRIGGER update_%s_updated_at
                        BEFORE UPDATE ON %I.%I
                        FOR EACH ROW EXECUTE FUNCTION update_updated_at()',
                               t.table_name, t.table_schema, t.table_name);
            END LOOP;
    END $$;

-- Создаем индексы
CREATE INDEX IF NOT EXISTS idx_news_category ON news.news(category_id);
CREATE INDEX IF NOT EXISTS idx_news_author ON news.news(author_id);
CREATE INDEX IF NOT EXISTS idx_comments_news ON news.comments(news_id);
CREATE INDEX IF NOT EXISTS idx_comments_author ON news.comments(author_id);
