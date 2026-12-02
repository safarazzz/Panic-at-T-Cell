package model;

import java.util.List;

/**
 * KontrakModelGame
 * Contract interface for the Gameplay Model layer (implemented by GameState).
 */
public interface KontrakModelGame {
    Player getPlayer();
    int getCurrentLevel();
    int getCurrentScore();
    void addScore(int points);
    int getCurrentFire();
    int getEffectiveFire();
    void addFire(int bonus);
    void addTemporaryFire(int bonus);
    int getWaveNumber();
    int getMaxWavesForLevel();

    // Ammo capacity (fire) and 2.5-second reload system
    int getCurrentAmmo();
    int getMaxAmmo();
    boolean isReloading();
    double getReloadTimer();
    boolean canShootAmmo();
    void consumeAmmo();
    void startReload();
    void updateReload(double deltaSeconds);

    BunkerCore getBunker();
    PlayerHero getHero();
    List<OrganCell> getCells();
    List<MinionHealer> getHealers();
    List<MinionFighter> getFighters();
    List<Bacteria> getBacteriaList();
    List<Projectile> getProjectiles();
    List<Potion> getPotions();

    void triggerHealerSpawn();
    void triggerFighterSpawn();
    double getHealerSpawnCooldown();
    double getFighterSpawnCooldown();
    boolean canSpawnHealer();
    boolean canSpawnFighter();
    void updateCooldowns(double deltaSeconds);

    int getAliveCellsCount();
    int getInfectedCellsCount();

    boolean isGameOver();
    void setGameOver(boolean gameOver);
    boolean isWaveCleared();
    void setWaveCleared(boolean waveCleared);
    double getWaveClearDelay();
    void setWaveClearDelay(double waveClearDelay);

    // 2-second preparation rest at the start of each wave
    boolean isWaveStarting();
    void setWaveStarting(boolean waveStarting);
    double getWaveStartDelay();
    void setWaveStartDelay(double waveStartDelay);

    double getSpawnTimer();
    void setSpawnTimer(double spawnTimer);
    double getSpawnInterval();
    int getEnemiesToSpawn();
    int getEnemiesSpawned();
    void incrementEnemiesSpawned();

    void nextWave();
    void nextLevel();
    void initGameWorld();
}
