CREATE DATABASE IF NOT EXISTS ved_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ved_db;
DROP TABLE IF EXISTS pet;
DROP TABLE IF EXISTS study_log;
DROP TABLE IF EXISTS quiz_results;
DROP TABLE IF EXISTS flashcard_progress;
DROP TABLE IF EXISTS search_history;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS words;
CREATE TABLE words (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    word          VARCHAR(100) COLLATE utf8mb4_bin NOT NULL,
    pronunciation VARCHAR(100),
    word_type     VARCHAR(50),
    meaning       TEXT NOT NULL,
    example       TEXT,
    lang          CHAR(2) NOT NULL DEFAULT 'en',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_words_lang_word UNIQUE (lang, word),
    CONSTRAINT chk_words_lang CHECK (lang IN ('en', 'vi'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Day 6: user accounts. The real password is never stored, only salt + SHA-256 hash.
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(30) NOT NULL,
    password_hash CHAR(64) NOT NULL,
    salt          CHAR(32) NOT NULL,
    role          VARCHAR(10) NOT NULL DEFAULT 'user',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT chk_users_role CHECK (role IN ('admin', 'user'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Favorites and history now belong to one user
CREATE TABLE favorites (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    user_id  INT NOT NULL,
    word_id  INT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_favorites_user_word UNIQUE (user_id, word_id),
    CONSTRAINT fk_favorites_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_favorites_word FOREIGN KEY (word_id)
        REFERENCES words(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE search_history (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    word_id     INT NOT NULL,
    searched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_history_user_time (user_id, searched_at),
    CONSTRAINT fk_history_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_history_word FOREIGN KEY (word_id)
        REFERENCES words(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Which words each user knows (from Flashcards)
CREATE TABLE IF NOT EXISTS flashcard_progress (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    word_id     INT NOT NULL,
    known       BOOLEAN NOT NULL DEFAULT FALSE,
    reviewed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_flashcard_user_word UNIQUE (user_id, word_id),
    CONSTRAINT fk_flashcard_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_flashcard_word FOREIGN KEY (word_id) REFERENCES words(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- One row per finished quiz
CREATE TABLE IF NOT EXISTS quiz_results (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    user_id  INT NOT NULL,
    score    INT NOT NULL,
    total    INT NOT NULL,
    taken_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_quiz_score CHECK (score >= 0 AND score <= total),
    CONSTRAINT fk_quiz_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- How many things the user did on each day (for the chart and the streak)
CREATE TABLE IF NOT EXISTS study_log (
    user_id    INT NOT NULL,
    study_date DATE NOT NULL,
    actions    INT NOT NULL DEFAULT 0,
    PRIMARY KEY (user_id, study_date),
    CONSTRAINT fk_study_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- The pet of each user
CREATE TABLE IF NOT EXISTS pet (
    user_id     INT PRIMARY KEY,
    type        VARCHAR(10) NOT NULL DEFAULT 'cat',
    name        VARCHAR(20) NOT NULL DEFAULT 'Mochi',
    exp         INT NOT NULL DEFAULT 0,
    happiness   INT NOT NULL DEFAULT 80,
    last_active DATE NOT NULL,
    CONSTRAINT chk_pet_type CHECK (type IN ('rat', 'ox', 'tiger', 'cat', 'dragon', 'snake', 'horse', 'goat', 'monkey', 'rooster', 'dog', 'pig')),
    CONSTRAINT chk_pet_happiness CHECK (happiness BETWEEN 0 AND 100),
    CONSTRAINT fk_pet_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Default admin account. Username: admin   Password: admin123
INSERT INTO users (username, password_hash, salt, role) VALUES
('admin', 'd3ee1ee4e139bd74fd095d186ca929518d68487a548c9b0bf90624105868290d',
 '3f9a1c7e5b2d4a6c8e0f1a2b3c4d5e6f', 'admin');

INSERT INTO words (word, pronunciation, word_type, meaning, example, lang) VALUES
('hello', '/həˈləʊ/', 'interjection', 'xin chào', 'Hello, how are you?', 'en'),
('apple', '/ˈæp.əl/', 'noun', 'quả táo', 'She eats an apple every day.', 'en'),
('book', '/bʊk/', 'noun', 'quyển sách; đặt trước (vé, phòng)', 'I am reading a good book.', 'en'),
('beautiful', '/ˈbjuː.tɪ.fəl/', 'adjective', 'đẹp', 'What a beautiful day!', 'en'),
('run', '/rʌn/', 'verb', 'chạy', 'He runs every morning.', 'en'),
('xin chào', '', 'interjection', 'hello', 'Xin chào, bạn khỏe không?', 'vi'),
('quả táo', '', 'noun', 'apple', 'Tôi ăn một quả táo.', 'vi'),
('sách', '', 'noun', 'book', 'Đây là quyển sách của tôi.', 'vi'),
('đẹp', '', 'adjective', 'beautiful; pretty', 'Hôm nay trời đẹp.', 'vi'),
('chạy', '', 'verb', 'to run', 'Anh ấy chạy mỗi sáng.', 'vi'),
('ca', '', 'noun', 'shift (at work); song', 'Tôi làm ca đêm.', 'vi'),
('cá', '', 'noun', 'fish', 'Con cá bơi trong hồ.', 'vi');
