-- ========================================================
-- Database: dbecowarrior
-- Project: Tugas Masa Depan (TMD) DPBO - Panic at T-Cell!
-- ========================================================

CREATE DATABASE IF NOT EXISTS dbecowarrior;
USE dbecowarrior;

-- --------------------------------------------------------
-- Table: tachievement
-- Column mapping according to the assignment specification:
-- 1. username    : Agent / player name (Primary Key)
-- 2. achievement : Highest level reached by the player
-- 3. destroyer   : Total accumulated player score
-- 4. fire        : Player ammo capacity & fighter minion attack power
-- --------------------------------------------------------

CREATE TABLE IF NOT EXISTS tachievement (
    username VARCHAR(255) NOT NULL,
    achievement INT NOT NULL DEFAULT 1,
    destroyer INT NOT NULL DEFAULT 0,
    fire INT NOT NULL DEFAULT 10,
    PRIMARY KEY (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------
-- Initial Seed Data (5 Bio-Immunity themed player records)
-- Ordered by achievement (Level) and destroyer (Total Score)
-- --------------------------------------------------------

INSERT INTO tachievement (username, achievement, destroyer, fire) VALUES
('CellCommander', 5, 12500, 35),
('ImmunoAgent', 4, 8900, 25),
('LeukoHero', 3, 5600, 20),
('MacroFighter', 2, 3200, 15),
('NanoDefender', 1, 1400, 10)
ON DUPLICATE KEY UPDATE 
    achievement = VALUES(achievement),
    destroyer = VALUES(destroyer),
    fire = VALUES(fire);
