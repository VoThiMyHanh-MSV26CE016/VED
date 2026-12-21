-- Batch 2: tables for Flashcards, Quiz and Statistics.
-- Safe to run on the existing database: it does not touch words, users or favorites.
SET NAMES utf8mb4;
USE ved_db;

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
