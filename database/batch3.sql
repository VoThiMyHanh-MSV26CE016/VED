-- Batch 3: the pet of each user. Safe to run on the existing database (and safe to run again).
SET NAMES utf8mb4;
USE ved_db;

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

-- If the pet table was made by an older copy of this file,
-- replace the old rule with the new list of the 12 zodiac animals.
-- An animal that is no longer in the list (e.g. 'bunny') becomes a cat.
ALTER TABLE pet DROP CONSTRAINT IF EXISTS chk_pet_type;
UPDATE pet SET type = 'cat'
WHERE type NOT IN ('rat', 'ox', 'tiger', 'cat', 'dragon', 'snake', 'horse', 'goat', 'monkey', 'rooster', 'dog', 'pig');
ALTER TABLE pet ADD CONSTRAINT chk_pet_type
    CHECK (type IN ('rat', 'ox', 'tiger', 'cat', 'dragon', 'snake', 'horse', 'goat', 'monkey', 'rooster', 'dog', 'pig'));
