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
        public boolean moving;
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
        public boolean acting;
        public double targetX, targetY;
    }

    public static class EnemyRender {
        public double x, y, centerX;
        public int width, height;
        public int hp, maxHp;
        public String type; // "NORMAL", "SWIFT", "TANK"
        public boolean hitFlashing;
        public boolean attacking;
    }

    public static class ProjectileRender {
        public double x, y;
        public boolean antibody;
    }

    public static class FloatingTextRender {
        public double x, y;
        public String text;
        public float alpha;
        public int r, g, b;
    }

    // HUD & Status
    public String playerUsername = "";
    public int currentLevel = 1;
    public int waveNumber = 1;
    public int maxWaves = 1;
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

    // Efek Aktivasi Power-Up HEAL_ALL_CELLS (Screen Flash & Shockwave)
    public float healFlashAlpha = 0f;
    public boolean healWaveActive = false;
    public double healWaveX = 0;
    public double healWaveY = 0;
    public double healWaveRadius = 0;
    public float healWaveAlpha = 0f;

    // Efek Spawn Ripple Lymph Core
    public boolean bunkerRippleActive = false;
    public double bunkerRippleProgress = 0; // 0.0 -> 1.0

    // Entitas Render
    public BunkerRender bunker;
    public HeroRender hero;
    public final List<CellRender> cells = new ArrayList<>();
    public final List<PotionRender> potions = new ArrayList<>();
    public final List<EntityRender> healers = new ArrayList<>();
    public final List<EntityRender> fighters = new ArrayList<>();
    public final List<EnemyRender> enemies = new ArrayList<>();
    public final List<ProjectileRender> projectiles = new ArrayList<>();
    public final List<FloatingTextRender> floatingTexts = new ArrayList<>();
}
