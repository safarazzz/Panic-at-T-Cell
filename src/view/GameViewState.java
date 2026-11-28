package view;

import java.util.ArrayList;
import java.util.List;

/**
 * GameViewState
 * DTO (Data Transfer Object) khusus lapisan View untuk menyimpan snapshot data render setiap frame.
 * Dengan adanya kelas ini, GameView tidak perlu meng-import atau mengakses package model sama sekali (Strict MVP).
 */
public class GameViewState {

    public static class BunkerRender {
        public double x, y, centerX, centerY;
        public int width, height;
    }

    public static class HeroRender {
        public boolean alive;
        public double x, y;
        public int width, height;
        public String facing; // "DOWN", "UP", "LEFT", "RIGHT"
    }

    public static class CellRender {
        public double x, y;
        public int width, height;
        public boolean healthy;
        public boolean infected;
        public boolean dead;
        public boolean immune;
        public boolean beingAttacked;
        public boolean beingHealed;
        public double infectionProgress;
        public int deathFrameIndex;
    }

    public static class PotionRender {
        public double x, y;
        public String type; // "PERMANENT_FIRE", "TEMPORARY_WAVE_DAMAGE", "HEAL_ALL_CELLS"
    }

    public static class EntityRender {
        public double x, y;
    }

    public static class EnemyRender {
        public double x, y, centerX;
        public int hp, maxHp;
    }

    public static class ProjectileRender {
        public double x, y;
        public boolean antibody;
    }

    // HUD & Status
    public String playerUsername = "";
    public int currentLevel = 1;
    public int waveNumber = 1;
    public int currentScore = 0;
    public int currentFire = 10;

    // Amunisi & Reload 2.5s
    public int currentAmmo = 10;
    public int maxAmmo = 10;
    public boolean reloading = false;
    public double reloadTimer = 0;

    public int aliveCellsCount = 0;
    public int totalCellsCount = 0;
    public int infectedCellsCount = 0;

    public double healerCooldown = 0;
    public boolean canSpawnHealer = true;
    public double fighterCooldown = 0;
    public boolean canSpawnFighter = true;

    public boolean gameOver = false;
    public boolean waveCleared = false;
    public boolean waveStarting = false;
    public double waveStartDelay = 0;

    // Entitas Render
    public BunkerRender bunker;
    public HeroRender hero;
    public final List<CellRender> cells = new ArrayList<>();
    public final List<PotionRender> potions = new ArrayList<>();
    public final List<EntityRender> healers = new ArrayList<>();
    public final List<EntityRender> fighters = new ArrayList<>();
    public final List<EnemyRender> enemies = new ArrayList<>();
    public final List<ProjectileRender> projectiles = new ArrayList<>();
}
