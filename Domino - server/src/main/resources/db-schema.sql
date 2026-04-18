-- H2数据库Schema文件

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    subscription_type VARCHAR(20) DEFAULT 'free',
    created_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_time TIMESTAMP NULL,
    status VARCHAR(20) DEFAULT 'active',
    role VARCHAR(20) DEFAULT 'USER'
);

CREATE INDEX IF NOT EXISTS idx_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_email ON users(email);

-- 查询历史表
CREATE TABLE IF NOT EXISTS query_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    original_text TEXT NOT NULL,
    cleaned_text TEXT NOT NULL,
    query_count INT NOT NULL DEFAULT 0,
    query_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'completed',
    processing_time INT DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_query_user_id ON query_history(user_id);
CREATE INDEX IF NOT EXISTS idx_query_time ON query_history(query_time);

-- 音标结果表
CREATE TABLE IF NOT EXISTS phonetic_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    query_id BIGINT NOT NULL,
    word VARCHAR(100) NOT NULL,
    uk_phonetic VARCHAR(50) NULL,
    us_phonetic VARCHAR(50) NULL,
    audio_url VARCHAR(255) NULL,
    uk_audio VARCHAR(255) NULL,
    us_audio VARCHAR(255) NULL,
    en_definition TEXT NULL,
    zh_definition TEXT NULL,
    confidence_score DECIMAL(3,2) DEFAULT 1.00,
    source VARCHAR(50) DEFAULT 'api',
    has_error BOOLEAN DEFAULT FALSE,
    error_message VARCHAR(255) NULL,
    FOREIGN KEY (query_id) REFERENCES query_history(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_phonetic_query_id ON phonetic_results(query_id);
CREATE INDEX IF NOT EXISTS idx_phonetic_word ON phonetic_results(word);
CREATE INDEX IF NOT EXISTS idx_query_word ON phonetic_results(query_id, word);

-- 音标缓存表
CREATE TABLE IF NOT EXISTS phonetic_cache (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    word VARCHAR(100) NOT NULL UNIQUE,
    uk_phonetic VARCHAR(50) NULL,
    us_phonetic VARCHAR(50) NULL,
    audio_url VARCHAR(255) NULL,
    uk_audio VARCHAR(255) NULL,
    us_audio VARCHAR(255) NULL,
    en_definition TEXT NULL,
    zh_definition TEXT NULL,
    confidence_score DECIMAL(3,2) DEFAULT 1.00,
    source VARCHAR(50) DEFAULT 'api',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    access_count INT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_cache_word ON phonetic_cache(word);
CREATE INDEX IF NOT EXISTS idx_cache_access_count ON phonetic_cache(access_count);

-- 用户收藏表
CREATE TABLE IF NOT EXISTS user_favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    word VARCHAR(100) NOT NULL,
    phonetic_data TEXT NULL,
    created_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remark VARCHAR(255) NULL,
    category VARCHAR(50) DEFAULT 'general',
    CONSTRAINT uk_user_word UNIQUE (user_id, word),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_favorites_user_id ON user_favorites(user_id);
CREATE INDEX IF NOT EXISTS idx_favorites_category ON user_favorites(category);

-- 用户已学习单词表
CREATE TABLE IF NOT EXISTS learned_words (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    word VARCHAR(100) NOT NULL,
    learned_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    proficiency_level INT DEFAULT 1,
    review_count INT DEFAULT 0,
    next_review_time TIMESTAMP NULL,
    CONSTRAINT uk_learned_user_word UNIQUE (user_id, word),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_learned_user_id ON learned_words(user_id);
CREATE INDEX IF NOT EXISTS idx_learned_time ON learned_words(learned_time);

-- 发音评分任务（MVP）
CREATE TABLE IF NOT EXISTS pronunciation_jobs (
    id VARCHAR(36) PRIMARY KEY,
    user_id BIGINT,
    reference_text VARCHAR(512),
    status VARCHAR(20) NOT NULL,
    accuracy DECIMAL(5,2),
    fluency DECIMAL(5,2),
    completeness DECIMAL(5,2),
    error_message VARCHAR(512),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- SRS 复习项（艾宾浩斯间隔由 interval_index 映射）
CREATE TABLE IF NOT EXISTS srs_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    word VARCHAR(100) NOT NULL,
    interval_index INT NOT NULL DEFAULT 0,
    next_review_date DATE NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_srs_user_word UNIQUE (user_id, word),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_srs_user_next ON srs_items(user_id, next_review_date);

-- 用户积分余额
CREATE TABLE IF NOT EXISTS user_reward_balance (
    user_id BIGINT PRIMARY KEY,
    points BIGINT NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 奖励流水（幂等键防重复发放）
CREATE TABLE IF NOT EXISTS reward_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    idempotency_key VARCHAR(160) NOT NULL,
    user_id BIGINT NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    points INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_reward_idem UNIQUE (idempotency_key),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 评论
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    target_type VARCHAR(32) NOT NULL,
    target_id VARCHAR(128) NOT NULL,
    body VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_comments_target ON comments(target_type, target_id);

-- 闯关题目表
CREATE TABLE IF NOT EXISTS quiz_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_type VARCHAR(32) NOT NULL,
    word VARCHAR(100) NOT NULL,
    uk_phonetic VARCHAR(50) NULL,
    us_phonetic VARCHAR(50) NULL,
    correct_answer VARCHAR(100) NOT NULL,
    option_a VARCHAR(100) NOT NULL,
    option_b VARCHAR(100) NOT NULL,
    option_c VARCHAR(100) NULL,
    option_d VARCHAR(100) NULL,
    difficulty INT DEFAULT 1,
    points_reward INT DEFAULT 10
);
CREATE INDEX IF NOT EXISTS idx_quiz_type ON quiz_questions(question_type);
CREATE INDEX IF NOT EXISTS idx_quiz_difficulty ON quiz_questions(difficulty);

-- 闯关答题记录表
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    user_answer VARCHAR(100) NOT NULL,
    is_correct BOOLEAN DEFAULT FALSE,
    points_earned INT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES quiz_questions(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_quiz_attempts_user ON quiz_attempts(user_id);
CREATE INDEX IF NOT EXISTS idx_quiz_attempts_question ON quiz_attempts(question_id);

-- 插入测试用户（密码：123456，使用BCrypt加密）
INSERT INTO users (username, email, password, subscription_type, status, role)
SELECT 'admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOcd7qa8qkrVm', 'premium', 'active', 'PREMIUM'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, email, password, subscription_type, status, role)
SELECT 'test_user', 'test@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOcd7qa8qkrVm', 'free', 'active', 'USER'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'test_user');

-- 手册检测用种子数据（user_id=1 为 admin）
INSERT INTO srs_items (user_id, word, interval_index, next_review_date)
SELECT 1, 'hello', 0, CURRENT_DATE
WHERE NOT EXISTS (SELECT 1 FROM srs_items WHERE user_id = 1 AND word = 'hello');

INSERT INTO user_reward_balance (user_id, points)
SELECT 1, 100
WHERE NOT EXISTS (SELECT 1 FROM user_reward_balance WHERE user_id = 1);

-- 闯关模式种子题目数据
INSERT INTO quiz_questions (question_type, word, uk_phonetic, us_phonetic, correct_answer, option_a, option_b, option_c, option_d, difficulty, points_reward) VALUES
('phonetic_select', 'hello', '/həˈləʊ/', '/hɛˈloʊ/', 'A', '/həˈləʊ/', '/hɛˈloʊ/', '/heˈloʊ/', '/huːˈləʊ/', 1, 10),
('phonetic_select', 'apple', '/ˈæpl/', '/ˈæpəl/', 'B', '/ˈæpəl/', '/ˈæpl/', '/ˈeɪpl/', '/ˈɑːpl/', 1, 10),
('phonetic_select', 'banana', '/bəˈnɑːnə/', '/bəˈnænə/', 'A', '/bəˈnɑːnə/', '/bəˈnænə/', '/bænənə/', '/bɑːˈnɑːnə/', 2, 15),
('word_select', '/kæt/', NULL, NULL, 'cat', 'cut', 'kit', 'coat', 1, 10),
('word_select', '/dɒg/', NULL, NULL, 'dog', 'duck', 'dig', 'dug', 1, 10),
('word_select', '/ˈbʌtərflaɪ/', NULL, NULL, 'butterfly', 'beautiful', 'batterfly', 'butterfli', 2, 15),
('word_select', '/ɪntrəˈdʌkʃn/', NULL, NULL, 'introduction', 'intruduction', 'introduction', 'introducton', 3, 20),
('pronunciation_match', 'water', '/ˈwɔːtər/', '/ˈwɑːtər/', 'A', 'water', 'warter', 'worter', 'waiter', 2, 15),
('pronunciation_match', 'school', '/skuːl/', '/skuːl/', 'B', 'school', 'skool', 'shcool', 'schoole', 1, 10),
('pronunciation_match', 'computer', '/kəmˈpjuːtər/', '/kəmˈpjuːtɚ/', 'A', 'computer', 'compueter', 'computor', 'compjuter', 3, 20);

-- 显示创建的表
SHOW TABLES;
