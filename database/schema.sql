-- VED database schema
-- WARNING: running this file again deletes all data

CREATE DATABASE IF NOT EXISTS ved_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ved_db;

DROP TABLE IF EXISTS search_history;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS words;

-- lang = 'en': English word, Vietnamese meaning
-- lang = 'vi': Vietnamese word, English meaning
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

CREATE TABLE favorites (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    word_id  INT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_favorites_word UNIQUE (word_id),
    CONSTRAINT fk_favorites_word FOREIGN KEY (word_id)
        REFERENCES words(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE search_history (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    word_id     INT NOT NULL,
    searched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_history_time (searched_at),
    CONSTRAINT fk_history_word FOREIGN KEY (word_id)
        REFERENCES words(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
