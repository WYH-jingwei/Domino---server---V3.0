-- MySQL数据库Schema文件
-- 从H2迁移到MySQL的优化版本

-- 设置字符集和排序规则
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    subscription_type VARCHAR(20) DEFAULT 'free',
    created_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_time TIMESTAMP NULL DEFAULT NULL,
    status VARCHAR(20) DEFAULT 'active',
    role VARCHAR(20) DEFAULT 'USER',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_query_user_id (user_id),
    INDEX idx_query_time (query_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
    FOREIGN KEY (query_id) REFERENCES query_history(id) ON DELETE CASCADE,
    INDEX idx_phonetic_query_id (query_id),
    INDEX idx_phonetic_word (word),
    INDEX idx_query_word (query_id, word)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    access_count INT DEFAULT 0,
    INDEX idx_cache_word (word),
    INDEX idx_cache_access_count (access_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_favorites_user_id (user_id),
    INDEX idx_favorites_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户已学习单词表
CREATE TABLE IF NOT EXISTS learned_words (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    word VARCHAR(100) NOT NULL,
    learned_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    proficiency_level INT DEFAULT 1,
    review_count INT DEFAULT 0,
    next_review_time TIMESTAMP NULL DEFAULT NULL,
    CONSTRAINT uk_learned_user_word UNIQUE (user_id, word),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_learned_user_id (user_id),
    INDEX idx_learned_time (learned_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- SRS 复习项（艾宾浩斯间隔由 interval_index 映射）
CREATE TABLE IF NOT EXISTS srs_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    word VARCHAR(100) NOT NULL,
    interval_index INT NOT NULL DEFAULT 0,
    next_review_date DATE NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_srs_user_word UNIQUE (user_id, word),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_srs_user_next (user_id, next_review_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户积分余额
CREATE TABLE IF NOT EXISTS user_reward_balance (
    user_id BIGINT PRIMARY KEY,
    points BIGINT NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 奖励流水（幂等键防重复发放）
CREATE TABLE IF NOT EXISTS reward_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    idempotency_key VARCHAR(160) NOT NULL,
    user_id BIGINT NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    points INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_reward_idemp UNIQUE (idempotency_key),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 评论
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    target_type VARCHAR(32) NOT NULL,
    target_id VARCHAR(128) NOT NULL,
    body VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_comments_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入测试用户（密码：123456，使用BCrypt加密）
INSERT INTO users (username, email, password, subscription_type, status, role)
SELECT 'admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOcd7qa8qkrVm', 'premium', 'active', 'PREMIUM'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, email, password, subscription_type, status, role)
SELECT 'test_user', 'test@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOcd7qa8qkrVm', 'free', 'active', 'USER'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'test_user');

-- 手册检测用种子数据（user_id=1 为 admin）
INSERT INTO srs_items (user_id, word, interval_index, next_review_date)
SELECT 1, 'hello', 0, CURDATE()
WHERE NOT EXISTS (SELECT 1 FROM srs_items WHERE user_id = 1 AND word = 'hello');

INSERT INTO user_reward_balance (user_id, points)
SELECT 1, 100
WHERE NOT EXISTS (SELECT 1 FROM user_reward_balance WHERE user_id = 1);

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- 显示创建的表
SHOW TABLES;