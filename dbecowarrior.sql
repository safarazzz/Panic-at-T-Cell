-- ========================================================
-- Database: dbecowarrior
-- Proyek: Tugas Masa Depan (TMD) DPBO - Bio-Immunity War
-- ========================================================

CREATE DATABASE IF NOT EXISTS dbecowarrior;
USE dbecowarrior;

-- --------------------------------------------------------
-- Tabel: tachievement
-- Catatan Pemetaan Atribut Sesuai Spesifikasi Tugas:
-- 1. username    : Nama agen / pemain (Primary Key)
-- 2. achievement : Level terakhir yang berhasil dicapai pemain
-- 3. destroyer   : Total skor akhir pemain (Kalkulasi Skor: (Kills * fire) + (Healed * 100) + (Level * 200))
-- 4. fire        : Firepower / Daya serang (Attack Power dasar & peningkatan dari potion)
-- --------------------------------------------------------

CREATE TABLE IF NOT EXISTS tachievement (
    username VARCHAR(255) NOT NULL,
    achievement INT NOT NULL DEFAULT 1,
    destroyer INT NOT NULL DEFAULT 0,
    fire INT NOT NULL DEFAULT 10,
    PRIMARY KEY (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------
-- Seed Awal (5 Data Pemain Bertema Bio-Immunity)
-- Terurut berdasarkan achievement (Level) & destroyer (Total Skor)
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
