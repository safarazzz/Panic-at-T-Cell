package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * GameState
 * Holds all active game world state and statistics:
 * - Entities: PlayerHero, OrganCell, MinionHealer, MinionFighter, Bacteria, Projectile, Potion.
 * - Stats: Level (achievement), Total Score (destroyer), Ammo Capacity (fire), Wave.
 * - Mechanics: 2.5-second reload, 2-second wave preparation rest, shared 3-second minion spawn cooldown,
 *   and Minimum Distance Scatter placement for organ cells.
 */
public class GameState implements KontrakModelGame {

    private final Player player;
    private int currentLevel;
    private int currentScore;
    private int currentFire;        // Permanent ammo capacity & fighter damage (persisted to DB)
    private int temporaryFireBonus; // Temporary per-wave bonus from Green Orbs (not persisted to DB)
    private int currentAmmo;
    private double reloadTimer;
    public static final double RELOAD_DURATION = 2.5; // Reload duration in seconds when ammo reaches 0

    private int waveNumber;

    private BunkerCore bunker;
    private PlayerHero hero;
    private final List<OrganCell> cells;
    private final List<MinionHealer> healers;
    private final List<MinionFighter> fighters;
    private final List<Bacteria> bacteriaList;
    private final List<Projectile> projectiles;
    private final List<Potion> potions;

    private double spawnTimer;
    private double spawnInterval;
    private int enemiesToSpawn;
    private int enemiesSpawned;

    // Shared minion spawn cooldown (3.0 seconds)
    private double healerSpawnCooldown;
    private double fighterSpawnCooldown;
    public static final double COOLDOWN_MAX = 3.0;

    private boolean gameOver;
    private boolean waveCleared;
    private double waveClearDelay;

    // 2-second preparation rest at the beginning of every wave (including wave 1)
    private boolean waveStarting;
    private double waveStartDelay;
    public static final double WAVE_REST_DURATION = 2.0;

    public GameState(Player player) {
        this.player = player;
        this.currentLevel = Math.max(1, player.getAchievement());
        this.currentScore = player.getDestroyer();
        this.currentFire = Math.max(10, player.getFire());
        this.temporaryFireBonus = 0;
        this.currentAmmo = this.currentFire;
        this.reloadTimer = 0;
        this.waveNumber = 1;

        this.cells = new ArrayList<>();
        this.healers = new ArrayList<>();
        this.fighters = new ArrayList<>();
        this.bacteriaList = new ArrayList<>();
        this.projectiles = new ArrayList<>();
        this.potions = new ArrayList<>();

        initGameWorld();
    }

    public void initGameWorld() {
        this.bunker = new BunkerCore(480, 370);
        this.hero = new PlayerHero(480, 420);

        healers.clear();
        fighters.clear();
        bacteriaList.clear();
        projectiles.clear();
        potions.clear();

        this.healerSpawnCooldown = 0;
        this.fighterSpawnCooldown = 0;
        this.temporaryFireBonus = 0;
        this.currentAmmo = this.currentFire;
        this.reloadTimer = 0;
        this.gameOver = false;
        this.waveCleared = false;
        this.waveClearDelay = 0;

        // Spawn 1 initial Healer and 1 initial Fighter near the Lymph Core
        healers.add(new MinionHealer(450, 390));
        fighters.add(new MinionFighter(510, 390));

        // Scatter organ cells randomly based on current level
        generateRandomCells();

        // Prepare Wave 1 with a 2-second rest
        prepareWave();
    }

    /**
     * Minimum Distance Scatter algorithm:
     * Places organ cells randomly across the arena without overlapping each other or the central bunker.
     */
    public void generateRandomCells() {
        cells.clear();
        Random rand = new Random();

        int cellCount = Math.min(14, 8 + currentLevel);
        double bunkerX = bunker.getCenterX();
        double bunkerY = bunker.getCenterY();

        int attempts = 0;
        while (cells.size() < cellCount && attempts < 1000) {
            attempts++;
            double rx = 80 + rand.nextInt(800);
            double ry = 110 + rand.nextInt(490);

            double dxBunker = rx - bunkerX;
            double dyBunker = ry - bunkerY;
            if (Math.sqrt(dxBunker * dxBunker + dyBunker * dyBunker) < 115) {
                continue;
            }

            boolean overlap = false;
            for (OrganCell existing : cells) {
                double dx = rx - existing.getX();
                double dy = ry - existing.getY();
                if (Math.sqrt(dx * dx + dy * dy) < 70) {
                    overlap = true;
                    break;
                }
            }

            if (!overlap) {
                cells.add(new OrganCell(rx, ry));
            }
        }
    }

    @Override
    public int getMaxWavesForLevel() {
        if (currentLevel <= 3) return 1; // Level 1-3: 1 wave
        if (currentLevel <= 5) return 2; // Level 4-5: 2 waves
        return 3;                        // Level > 5: 3 waves
    }

    public void prepareWave() {
        // Wave 1 is fast, Wave 2 is 1.5x longer than Wave 1, Wave 3 is 2x Wave 1
        int wave1Enemies = 4 + Math.min(4, currentLevel);
        if (waveNumber == 1) {
            this.enemiesToSpawn = wave1Enemies;
        } else if (waveNumber == 2) {
            this.enemiesToSpawn = (int) Math.round(wave1Enemies * 1.5);
        } else {
            this.enemiesToSpawn = wave1Enemies * 2;
        }
        this.enemiesSpawned = 0;
        this.spawnInterval = Math.max(1.8, 2.8 - (currentLevel * 0.12));
        this.spawnTimer = 0.6;
        this.waveCleared = false;

        // Give the player a 2-second rest before wave enemies start spawning
        this.waveStarting = true;
        this.waveStartDelay = WAVE_REST_DURATION;
    }

    /**
     * Lightweight transition between waves within the same level (player rest period):
     * - Keeps all minions, player position, organ cells, and dropped power-ups intact.
     * - Clears remaining projectiles/enemies, expires temporary wave buffs, and refills ammo.
     */
    private void prepareForNextWaveRest() {
        bacteriaList.clear();
        projectiles.clear();
        this.temporaryFireBonus = 0;
        this.currentAmmo = this.currentFire;
        this.reloadTimer = 0;
    }

    /**
     * Full stage reset when advancing to the next level (except floor power-ups).
     */
    private void resetForNewLevel() {
        if (hero != null) {
            hero.setX(480);
            hero.setY(420);
            hero.resetMovement();
        }

        healers.clear();
        fighters.clear();
        healers.add(new MinionHealer(450, 390));
        fighters.add(new MinionFighter(510, 390));

        bacteriaList.clear();
        projectiles.clear();

        this.healerSpawnCooldown = 0;
        this.fighterSpawnCooldown = 0;
        this.temporaryFireBonus = 0;
        this.currentAmmo = this.currentFire;
        this.reloadTimer = 0;

        generateRandomCells();
    }

    @Override
    public void nextWave() {
        waveNumber++;
        prepareForNextWaveRest();
        prepareWave();
    }

    @Override
    public void nextLevel() {
        currentLevel++;
        waveNumber = 1;
        resetForNewLevel();
        prepareWave();
    }

    // ==========================================
    // AMMO (FIRE) & 2.5-SECOND RELOAD SYSTEM
    // ==========================================

    @Override
    public int getCurrentAmmo() {
        return currentAmmo;
    }

    @Override
    public int getMaxAmmo() {
        return currentFire + temporaryFireBonus;
    }

    @Override
    public boolean isReloading() {
        return reloadTimer > 0;
    }

    @Override
    public double getReloadTimer() {
        return reloadTimer;
    }

    @Override
    public boolean canShootAmmo() {
        return reloadTimer <= 0 && currentAmmo > 0;
    }

    @Override
    public void consumeAmmo() {
        if (currentAmmo > 0) {
            currentAmmo--;
            if (currentAmmo <= 0) {
                startReload();
            }
        }
    }

    @Override
    public void startReload() {
        if (reloadTimer <= 0 && currentAmmo < getMaxAmmo()) {
            reloadTimer = RELOAD_DURATION;
        }
    }

    @Override
    public void updateReload(double deltaSeconds) {
        if (reloadTimer > 0) {
            reloadTimer -= deltaSeconds;
            if (reloadTimer <= 0) {
                reloadTimer = 0;
                currentAmmo = getMaxAmmo();
            }
        }
    }

    // ==========================================
    // GETTERS & SETTERS
    // ==========================================

    @Override public Player getPlayer() { return player; }
    @Override public int getCurrentLevel() { return currentLevel; }
    @Override public int getCurrentScore() { return currentScore; }
    @Override public void addScore(int points) { this.currentScore += points; }
    @Override public int getCurrentFire() { return currentFire; }
    @Override public int getEffectiveFire() { return currentFire + temporaryFireBonus; }

    @Override
    public void addFire(int bonus) {
        this.currentFire += bonus;
        this.currentAmmo = Math.min(getMaxAmmo(), this.currentAmmo + bonus);
    }

    @Override
    public void addTemporaryFire(int bonus) {
        this.temporaryFireBonus += bonus;
        this.currentAmmo = Math.min(getMaxAmmo(), this.currentAmmo + bonus);
    }

    @Override public int getWaveNumber() { return waveNumber; }

    @Override public BunkerCore getBunker() { return bunker; }
    @Override public PlayerHero getHero() { return hero; }
    @Override public List<OrganCell> getCells() { return cells; }
    @Override public List<MinionHealer> getHealers() { return healers; }
    @Override public List<MinionFighter> getFighters() { return fighters; }
    @Override public List<Bacteria> getBacteriaList() { return bacteriaList; }
    @Override public List<Projectile> getProjectiles() { return projectiles; }
    @Override public List<Potion> getPotions() { return potions; }

    @Override public double getHealerSpawnCooldown() { return healerSpawnCooldown; }
    @Override public double getFighterSpawnCooldown() { return fighterSpawnCooldown; }

    @Override public boolean canSpawnHealer() { return healerSpawnCooldown <= 0; }
    @Override public boolean canSpawnFighter() { return fighterSpawnCooldown <= 0; }

    @Override
    public void triggerHealerSpawn() {
        if (canSpawnHealer()) {
            healers.add(new MinionHealer(bunker.getCenterX() - 15, bunker.getCenterY() + 10));
            // Shared cooldown: Lymph Core can only spawn 1 minion at a time
            healerSpawnCooldown = COOLDOWN_MAX;
            fighterSpawnCooldown = COOLDOWN_MAX;
        }
    }

    @Override
    public void triggerFighterSpawn() {
        if (canSpawnFighter()) {
            fighters.add(new MinionFighter(bunker.getCenterX() + 15, bunker.getCenterY() + 10));
            // Shared cooldown: Lymph Core can only spawn 1 minion at a time
            healerSpawnCooldown = COOLDOWN_MAX;
            fighterSpawnCooldown = COOLDOWN_MAX;
        }
    }

    @Override
    public void updateCooldowns(double deltaSeconds) {
        if (healerSpawnCooldown > 0) healerSpawnCooldown -= deltaSeconds;
        if (fighterSpawnCooldown > 0) fighterSpawnCooldown -= deltaSeconds;
    }

    @Override
    public int getAliveCellsCount() {
        int count = 0;
        for (OrganCell c : cells) {
            if (c.isAlive() && !c.isDead()) count++;
        }
        return count;
    }

    @Override
    public int getInfectedCellsCount() {
        int count = 0;
        for (OrganCell c : cells) {
            if (c.isAlive() && c.isInfected()) count++;
        }
        return count;
    }

    @Override public boolean isGameOver() { return gameOver; }
    @Override public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }

    @Override public boolean isWaveCleared() { return waveCleared; }
    @Override public void setWaveCleared(boolean waveCleared) { this.waveCleared = waveCleared; }

    @Override public double getWaveClearDelay() { return waveClearDelay; }
    @Override public void setWaveClearDelay(double waveClearDelay) { this.waveClearDelay = waveClearDelay; }

    @Override public boolean isWaveStarting() { return waveStarting; }
    @Override public void setWaveStarting(boolean waveStarting) { this.waveStarting = waveStarting; }

    @Override public double getWaveStartDelay() { return waveStartDelay; }
    @Override public void setWaveStartDelay(double waveStartDelay) { this.waveStartDelay = waveStartDelay; }

    @Override public double getSpawnTimer() { return spawnTimer; }
    @Override public void setSpawnTimer(double spawnTimer) { this.spawnTimer = spawnTimer; }
    @Override public double getSpawnInterval() { return spawnInterval; }
    @Override public int getEnemiesToSpawn() { return enemiesToSpawn; }
    @Override public int getEnemiesSpawned() { return enemiesSpawned; }
    @Override public void incrementEnemiesSpawned() { this.enemiesSpawned++; }
}
