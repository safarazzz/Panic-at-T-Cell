package presenter;

import model.*;
import view.GameViewState;
import view.KontrakViewGame;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Random;

/**
 * GamePresenter
 * Mengatur jalannya Game Loop 60 FPS menggunakan Thread / Runnable (Sesuai rubrik wajib Bu Rosa).
 * Menghubungkan GameView dengan GameState (Model) dan PlayerDAO:
 * - Menangani input W A S D, Hotkey [Q] (Pemadam), [E] (Penyerang), [R] (Reload),
 *   Klik Mouse (Tembak Penawar dengan sistem kapasitas peluru & reload 2.5s), dan [ESC/SPACE] (Pause Menu).
 * - Menjalankan AI Minion Pemadam, Minion Penyerang, Musuh Kuman, dan jeda istirahat 2 detik tiap awal wave.
 */
public class GamePresenter implements KontrakPresenterGame, Runnable, KeyListener, MouseListener {

    private final KontrakViewGame view;
    private final KontrakModelGame state;
    private final KontrakModelMenu playerDAO;
    private final Runnable onGameOverOrExit;

    private Thread gameThread;
    private volatile boolean running;
    private volatile boolean paused;
    private final Random rand;
    private double walkSoundTimer = 0;
    private double healFlashTimer = 0;
    private static final double HEAL_FLASH_DURATION = 0.55;
    private double healWaveX = 0;
    private double healWaveY = 0;
    private double bunkerRippleTimer = 0;
    private static final double BUNKER_RIPPLE_DURATION = 0.45;
    private final java.util.List<FloatingText> floatingTexts = new java.util.ArrayList<>();
    private volatile boolean pendingRetry = false;
    private volatile boolean pendingSpawnHealer = false;
    private volatile boolean pendingSpawnFighter = false;
    private volatile boolean pendingReload = false;
    private volatile boolean pendingAdvanceWave = false;
    private final java.util.concurrent.ConcurrentLinkedQueue<int[]> pendingShots = new java.util.concurrent.ConcurrentLinkedQueue<>();

    private static class FloatingText {
        double x, y;
        final String text;
        double life;
        final double maxLife;
        final int r, g, b;

        FloatingText(double x, double y, String text, double maxLife, int r, int g, int b) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.life = maxLife;
            this.maxLife = maxLife;
            this.r = r;
            this.g = g;
            this.b = b;
        }
    }

    public GamePresenter(KontrakViewGame view, KontrakModelGame state, KontrakModelMenu playerDAO, Runnable onGameOverOrExit) {
        this.view = view;
        this.state = state;
        this.playerDAO = playerDAO;
        this.onGameOverOrExit = onGameOverOrExit;
        this.rand = new Random();

        this.view.setPresenterListeners(this, this);
        this.view.setGameOverActions(
            new Runnable() {
                @Override
                public void run() {
                    SoundManager.getInstance().playUserClick();
                    retry();
                }
            },
            new Runnable() {
                @Override
                public void run() {
                    SoundManager.getInstance().playUserClick();
                    stop();
                }
            }
        );
    }

    public void retry() {
        pendingRetry = true;
        paused = false;
        view.requestFocusOnCanvas();
    }

    private void executeRetry() {
        floatingTexts.clear();
        pendingShots.clear();
        pendingSpawnHealer = false;
        pendingSpawnFighter = false;
        pendingReload = false;
        pendingAdvanceWave = false;
        healFlashTimer = 0;
        walkSoundTimer = 0;
        bunkerRippleTimer = 0;
        paused = false;
        state.initGameWorld();
        SoundManager.getInstance().playInGameBGM();
    }

    @Override
    public void start() {
        view.setVisible(true);
        view.requestFocusOnCanvas();
        SoundManager.getInstance().playInGameBGM();
        running = true;
        paused = false;
        gameThread = new Thread(this, "GameLoopThread");
        gameThread.start();
    }

    @Override
    public void stop() {
        running = false;
        SoundManager.getInstance().stopAll();
        saveProgressToDatabase();
        view.dispose();
        if (onGameOverOrExit != null) {
            onGameOverOrExit.run();
        }
    }

    /**
     * Membuka Menu Pause (Settings & Save & Quit) saat permainan sedang berjalan
     */
    private void openPauseMenu() {
        if (paused) return;
        paused = true;

        PlayerHero hero = state.getHero();
        if (hero != null) {
            hero.resetMovement();
        }

        view.showPauseMenu(
            new Runnable() {
                @Override
                public void run() {
                    paused = false;
                    view.requestFocusOnCanvas();
                }
            },
            new Runnable() {
                @Override
                public void run() {
                    stop();
                }
            }
        );
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        final double nsPerUpdate = 1_000_000_000.0 / 60.0; // 60 FPS target
        double delta = 0;

        while (running) {
            if (pendingRetry) {
                pendingRetry = false;
                executeRetry();
            }

            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerUpdate;
            lastTime = now;

            while (delta >= 1) {
                if (!paused) {
                    update(1.0 / 60.0);
                }
                delta--;
            }

            view.updateView(buildRenderState());

            try {
                Thread.sleep(16); // ~60 frame per detik
            } catch (InterruptedException ignored) {}
        }
    }

    /**
     * Mengonversi GameState (Model) menjadi snapshot GameViewState (View DTO)
     * agar lapisan View tidak perlu meng-import atau mengakses package model sama sekali.
     */
    private GameViewState buildRenderState() {
        GameViewState rs = new GameViewState();
        rs.playerUsername = state.getPlayer().getUsername();
        rs.currentLevel = state.getCurrentLevel();
        rs.waveNumber = state.getWaveNumber();
        rs.maxWaves = state.getMaxWavesForLevel();
        rs.currentScore = state.getCurrentScore();
        rs.currentFire = state.getCurrentFire();

        rs.currentAmmo = state.getCurrentAmmo();
        rs.maxAmmo = state.getMaxAmmo();
        rs.reloading = state.isReloading();
        rs.reloadTimer = state.getReloadTimer();

        rs.aliveCellsCount = state.getAliveCellsCount();
        rs.totalCellsCount = state.getCells().size();
        rs.infectedCellsCount = state.getInfectedCellsCount();

        rs.healerCooldown = state.getHealerSpawnCooldown();
        rs.canSpawnHealer = state.canSpawnHealer();
        rs.fighterCooldown = state.getFighterSpawnCooldown();
        rs.canSpawnFighter = state.canSpawnFighter();

        rs.gameOver = state.isGameOver();
        rs.waveCleared = state.isWaveCleared();
        rs.waveStarting = state.isWaveStarting();
        rs.waveStartDelay = state.getWaveStartDelay();

        if (healFlashTimer > 0) {
            double progress = healFlashTimer / HEAL_FLASH_DURATION; // 1.0 -> 0.0
            rs.healFlashAlpha = (float) Math.max(0.0, Math.min(0.15, progress * 0.15));
            rs.healWaveActive = true;
            rs.healWaveX = healWaveX;
            rs.healWaveY = healWaveY;
            rs.healWaveRadius = (1.0 - progress) * 520.0;
            rs.healWaveAlpha = (float) Math.max(0.0, Math.min(1.0, progress));
        }

        if (bunkerRippleTimer > 0) {
            rs.bunkerRippleActive = true;
            rs.bunkerRippleProgress = 1.0 - (bunkerRippleTimer / BUNKER_RIPPLE_DURATION);
        }

        BunkerCore b = state.getBunker();
        if (b != null) {
            GameViewState.BunkerRender br = new GameViewState.BunkerRender();
            br.x = b.getX();
            br.y = b.getY();
            br.centerX = b.getCenterX();
            br.centerY = b.getCenterY();
            br.width = b.getWidth();
            br.height = b.getHeight();
            rs.bunker = br;
        }

        PlayerHero h = state.getHero();
        if (h != null) {
            GameViewState.HeroRender hr = new GameViewState.HeroRender();
            hr.alive = h.isAlive();
            hr.moving = h.isMoving();
            hr.x = h.getX();
            hr.y = h.getY();
            hr.width = h.getWidth();
            hr.height = h.getHeight();
            hr.facing = h.getFacing().name();
            rs.hero = hr;
        }

        for (OrganCell c : state.getCells()) {
            GameViewState.CellRender cr = new GameViewState.CellRender();
            cr.x = c.getX();
            cr.y = c.getY();
            cr.width = c.getWidth();
            cr.height = c.getHeight();
            cr.healthy = c.isHealthy();
            cr.infected = c.isInfected();
            cr.dead = c.isDead();
            cr.immune = c.isImmune();
            cr.beingAttacked = c.isBeingAttacked();
            cr.beingHealed = c.isBeingHealed();
            cr.infectionProgress = c.getInfectionProgress();
            cr.deathFrameIndex = c.getDeathFrameIndex();
            rs.cells.add(cr);
        }

        for (Potion pot : state.getPotions()) {
            if (pot.isAlive()) {
                GameViewState.PotionRender pr = new GameViewState.PotionRender();
                pr.x = pot.getX();
                pr.y = pot.getY();
                pr.type = pot.getType().name();
                rs.potions.add(pr);
            }
        }

        for (MinionHealer healer : state.getHealers()) {
            if (healer.isAlive()) {
                GameViewState.EntityRender er = new GameViewState.EntityRender();
                er.x = healer.getX();
                er.y = healer.getY();
                OrganCell target = healer.getCurrentTarget();
                if (target != null && target.isAlive() && target.isInfected() && healer.distanceTo(target) <= 48.0) {
                    er.acting = true;
                    er.targetX = target.getCenterX();
                    er.targetY = target.getCenterY();
                }
                rs.healers.add(er);
            }
        }

        for (MinionFighter fighter : state.getFighters()) {
            if (fighter.isAlive()) {
                GameViewState.EntityRender er = new GameViewState.EntityRender();
                er.x = fighter.getX();
                er.y = fighter.getY();
                rs.fighters.add(er);
            }
        }

        for (Bacteria bac : state.getBacteriaList()) {
            if (bac.isAlive()) {
                GameViewState.EnemyRender er = new GameViewState.EnemyRender();
                er.x = bac.getX();
                er.y = bac.getY();
                er.centerX = bac.getCenterX();
                er.width = bac.getWidth();
                er.height = bac.getHeight();
                er.hp = bac.getHp();
                er.maxHp = bac.getMaxHp();
                er.type = bac.getType().name();
                er.hitFlashing = bac.isHitFlashing();
                er.attacking = bac.isAttacking();
                rs.enemies.add(er);
            }
        }

        for (Projectile p : state.getProjectiles()) {
            if (p.isAlive()) {
                GameViewState.ProjectileRender pr = new GameViewState.ProjectileRender();
                pr.x = p.getX();
                pr.y = p.getY();
                pr.antibody = (p.getType() == Projectile.Type.ANTIBODY);
                rs.projectiles.add(pr);
            }
        }

        for (FloatingText ft : floatingTexts) {
            GameViewState.FloatingTextRender ftr = new GameViewState.FloatingTextRender();
            ftr.x = ft.x;
            ftr.y = ft.y;
            ftr.text = ft.text;
            ftr.alpha = (float) Math.max(0.0, Math.min(1.0, ft.life / ft.maxLife));
            ftr.r = ft.r;
            ftr.g = ft.g;
            ftr.b = ft.b;
            rs.floatingTexts.add(ftr);
        }

        return rs;
    }

    /**
     * Update logika inti permainan setiap frame
     */
    private void update(double deltaSeconds) {
        if (state.isGameOver()) {
            return;
        }

        // Proses input antrean dari Swing EDT di GameLoopThread agar ArrayList aman dari ConcurrentModificationException
        processPendingInputs();

        // 1. Update Cooldown Spawner, Timer Reload Peluru (2.5s), Efek Flash, & Teks Melayang
        state.updateCooldowns(deltaSeconds);
        state.updateReload(deltaSeconds);
        updateFloatingTexts(deltaSeconds);
        if (healFlashTimer > 0) {
            healFlashTimer -= deltaSeconds;
            if (healFlashTimer < 0) healFlashTimer = 0;
        }
        if (bunkerRippleTimer > 0) {
            bunkerRippleTimer -= deltaSeconds;
            if (bunkerRippleTimer < 0) bunkerRippleTimer = 0;
        }

        // 2. Update Hero Pemain & Pengambilan Potion / Power-Up
        PlayerHero hero = state.getHero();
        if (hero != null && hero.isAlive()) {
            hero.update(deltaSeconds);

            if (hero.isMoving()) {
                walkSoundTimer -= deltaSeconds;
                if (walkSoundTimer <= 0) {
                    SoundManager.getInstance().playPlayerWalk();
                    walkSoundTimer = 0.28;
                }
            } else {
                walkSoundTimer = 0;
            }

            for (Potion pot : state.getPotions()) {
                if (pot.isAlive() && hero.collidesWith(pot)) {
                    pot.setAlive(false);
                    if (pot.getType() == Potion.Type.PERMANENT_FIRE) {
                        state.addFire(2); // Tambah kapasitas peluru (fire) permanen
                        state.addScore(100);
                        SoundManager.getInstance().playPowerUpOrbsOrBattery();
                        addFloatingText(pot.getCenterX(), pot.getY() - 6, "+2 AMMO CAPACITY!", 0xD4, 0xB4, 0x83);
                    } else if (pot.getType() == Potion.Type.HEAL_ALL_CELLS) {
                        // Power-Up: Sembuhkan seluruh sel yang sedang terinfeksi pada wave saat ini
                        int curedCount = 0;
                        for (OrganCell cell : state.getCells()) {
                            if (cell.isAlive() && cell.cureInstantly()) {
                                curedCount++;
                            }
                        }
                        state.addScore(100 + (curedCount * 100));
                        SoundManager.getInstance().playPowerUpHealthPlus();
                        if (curedCount > 0) {
                            SoundManager.getInstance().playCellHealed();
                        }
                        healFlashTimer = HEAL_FLASH_DURATION;
                        healWaveX = pot.getCenterX();
                        healWaveY = pot.getCenterY();
                        addFloatingText(pot.getCenterX(), pot.getY() - 6, "ALL CELLS HEALED!", 0x00, 0xE6, 0x76);
                    } else {
                        state.addTemporaryFire(4); // Tambah +4 peluru & damage sementara untuk wave ini (tidak masuk DB)
                        state.addScore(50);
                        SoundManager.getInstance().playPowerUpOrbsOrBattery();
                        addFloatingText(pot.getCenterX(), pot.getY() - 6, "+4 TEMP AMMO & DMG!", 0x9C, 0xE6, 0xA0);
                    }
                }
            }
        }

        // 3. Jeda Istirahat 2 Detik Awal Wave (Musuh belum spawn selama masa istirahat)
        if (state.isWaveStarting()) {
            double rest = state.getWaveStartDelay() - deltaSeconds;
            if (rest <= 0) {
                state.setWaveStartDelay(0);
                state.setWaveStarting(false);
            } else {
                state.setWaveStartDelay(rest);
            }

            // Tetap update potion di lantai selama masa istirahat
            for (Potion pot : state.getPotions()) {
                if (pot.isAlive()) {
                    pot.update(deltaSeconds);
                }
            }
            cleanupDeadEntities();
            return;
        }

        // Catat status mati sel sebelum update agar bisa memicu SFX sel_mati.WAV tepat saat mati
        java.util.List<OrganCell> cells = state.getCells();
        boolean[] wasDeadBefore = new boolean[cells.size()];
        for (int i = 0; i < cells.size(); i++) {
            wasDeadBefore[i] = cells.get(i).isDead();
        }

        // 4. Update Sel Organ
        for (OrganCell cell : cells) {
            cell.update(deltaSeconds);
        }

        // 5. Update Spawner Musuh (Kuman/Virus dari tepi luar layar)
        handleEnemySpawning(deltaSeconds);

        // 6. Update AI Musuh Kuman
        for (Bacteria bac : state.getBacteriaList()) {
            if (bac.isAlive()) {
                boolean attacked = bac.updateAI(deltaSeconds, cells);
                if (attacked) {
                    SoundManager.getInstance().playEnemyAttackCell();
                }
            }
        }

        // Cek apakah ada sel yang baru saja mati pada frame ini
        for (int i = 0; i < cells.size(); i++) {
            if (!wasDeadBefore[i] && cells.get(i).isDead()) {
                SoundManager.getInstance().playCellDead();
            }
        }

        // Cek Kondisi Kalah: Jika SEMUA sel organ mati -> Game Over!
        if (state.getAliveCellsCount() == 0) {
            state.setGameOver(true);
            SoundManager.getInstance().playLose();
            saveProgressToDatabase();
            return;
        }

        // 7. Update AI Minion Pemadam (Healer)
        for (MinionHealer healer : state.getHealers()) {
            if (healer.isAlive()) {
                int healResult = healer.updateAI(deltaSeconds, cells, state.getHealers(), state.getBunker());
                if (healResult > 0) {
                    SoundManager.getInstance().playMinionHealCell();
                }
                if (healResult == 2) {
                    SoundManager.getInstance().playCellHealed();
                }
            }
        }

        // 8. Update AI Minion Penyerang (Fighter)
        for (MinionFighter fighter : state.getFighters()) {
            if (fighter.isAlive()) {
                Projectile bullet = fighter.updateAI(deltaSeconds, state.getBacteriaList(), state.getFighters(), state.getBunker(), state.getEffectiveFire());
                if (bullet != null) {
                    state.getProjectiles().add(bullet);
                    SoundManager.getInstance().playMinionShoot();
                }
            }
        }

        // 9. Update Proyektil (Peluru Penyerang & Semprotan Penawar)
        handleProjectiles(deltaSeconds);

        // 10. Update Potions
        for (Potion pot : state.getPotions()) {
            if (pot.isAlive()) {
                pot.update(deltaSeconds);
            }
        }

        // Bersihkan objek yang sudah mati dari memory
        cleanupDeadEntities();

        // 11. Cek Penyelesaian Wave / Level
        handleWaveProgression(deltaSeconds);
    }

    private void processPendingInputs() {
        if (pendingAdvanceWave) {
            pendingAdvanceWave = false;
            if (state.isWaveCleared() && !state.isGameOver()) {
                SoundManager.getInstance().playUserClick();
                if (state.getWaveNumber() >= state.getMaxWavesForLevel()) {
                    state.nextLevel();
                    state.addScore(500);
                } else {
                    state.nextWave();
                }
                SoundManager.getInstance().playInGameBGM();
                return;
            }
        }

        if (pendingSpawnHealer) {
            pendingSpawnHealer = false;
            if (state.canSpawnHealer()) {
                state.triggerHealerSpawn();
                bunkerRippleTimer = BUNKER_RIPPLE_DURATION;
                SoundManager.getInstance().playSpawnMinionHealer();
            }
        }

        if (pendingSpawnFighter) {
            pendingSpawnFighter = false;
            if (state.canSpawnFighter()) {
                state.triggerFighterSpawn();
                bunkerRippleTimer = BUNKER_RIPPLE_DURATION;
                SoundManager.getInstance().playSpawnMinionAttacker();
            }
        }

        if (pendingReload) {
            pendingReload = false;
            boolean wasReloading = state.isReloading();
            state.startReload();
            if (!wasReloading && state.isReloading()) {
                SoundManager.getInstance().playPlayerReload();
            }
        }

        int[] shot;
        while ((shot = pendingShots.poll()) != null) {
            PlayerHero hero = state.getHero();
            if (hero != null && hero.isAlive() && hero.canShoot() && state.canShootAmmo() && !state.isGameOver()) {
                int tempBonus = state.getEffectiveFire() - state.getCurrentFire();
                Projectile spray = new Projectile(
                    hero.getCenterX(), hero.getCenterY(),
                    shot[0], shot[1],
                    Projectile.Type.HEAL_ANTIDOTE,
                    35 + tempBonus // Penyembuhan & damage (+bonus sementara dari Green Orbs)
                );
                state.getProjectiles().add(spray);
                hero.resetShootCooldown();
                boolean wasReloading = state.isReloading();
                state.consumeAmmo();
                SoundManager.getInstance().playPlayerShoot();
                if (!wasReloading && state.isReloading()) {
                    SoundManager.getInstance().playPlayerReload();
                }
            }
        }
    }

    private void handleEnemySpawning(double deltaSeconds) {
        if (state.getEnemiesSpawned() < state.getEnemiesToSpawn()) {
            double timer = state.getSpawnTimer() - deltaSeconds;
            if (timer <= 0) {
                spawnOneBacteria();
                state.setSpawnTimer(state.getSpawnInterval());
                state.incrementEnemiesSpawned();
            } else {
                state.setSpawnTimer(timer);
            }
        }
    }

    private void spawnOneBacteria() {
        int side = rand.nextInt(4); // 0: Atas, 1: Kanan, 2: Bawah, 3: Kiri
        double sx = 0, sy = 0;

        switch (side) {
            case 0: sx = rand.nextInt(900) + 30; sy = 65; break;
            case 1: sx = 940; sy = rand.nextInt(550) + 80; break;
            case 2: sx = rand.nextInt(900) + 30; sy = 650; break;
            case 3: sx = 20; sy = rand.nextInt(550) + 80; break;
        }

        int roll = rand.nextInt(100);
        Bacteria.Type enemyType;
        if (state.getCurrentLevel() == 1) {
            // Level 1: dominan Normal & Swift, sesekali Tank
            if (roll < 65) enemyType = Bacteria.Type.NORMAL;
            else if (roll < 90) enemyType = Bacteria.Type.SWIFT;
            else enemyType = Bacteria.Type.TANK;
        } else {
            // Level 2+: variasi lebih seimbang
            if (roll < 45) enemyType = Bacteria.Type.NORMAL;
            else if (roll < 75) enemyType = Bacteria.Type.SWIFT;
            else enemyType = Bacteria.Type.TANK;
        }

        state.getBacteriaList().add(new Bacteria(sx, sy, state.getCurrentLevel(), enemyType));
        SoundManager.getInstance().playEnemySpawn();
    }

    private void handleProjectiles(double deltaSeconds) {
        for (Projectile p : state.getProjectiles()) {
            if (!p.isAlive()) continue;

            p.update(deltaSeconds);

            if (p.getType() == Projectile.Type.ANTIBODY) {
                for (Bacteria bac : state.getBacteriaList()) {
                    if (bac.isAlive() && p.collidesWith(bac)) {
                        bac.takeDamage(p.getPower());
                        p.setAlive(false);

                        if (!bac.isAlive()) {
                            SoundManager.getInstance().playEnemyDead();
                            int killPoints = state.getCurrentFire() * 10;
                            state.addScore(killPoints);

                            // Peluang drop potion diturunkan menjadi 12% agar lebih seimbang dan langka
                            if (rand.nextInt(100) < 12) {
                                int roll = rand.nextInt(100);
                                Potion.Type pType;
                                if (roll < 40) {
                                    pType = Potion.Type.PERMANENT_FIRE; // ~4.8% per kill
                                } else if (roll < 75) {
                                    pType = Potion.Type.TEMPORARY_WAVE_DAMAGE;
                                } else {
                                    pType = Potion.Type.HEAL_ALL_CELLS; // Sembuhkan semua sel di wave ini
                                }
                                state.getPotions().add(new Potion(bac.getX(), bac.getY(), pType));
                            }
                        }
                        break;
                    }
                }
            } else if (p.getType() == Projectile.Type.HEAL_ANTIDOTE) {
                boolean hitSomething = false;

                // 1. Peluru Player juga bisa menyakiti & membunuh kuman/virus
                for (Bacteria bac : state.getBacteriaList()) {
                    if (bac.isAlive() && p.collidesWith(bac)) {
                        bac.takeDamage(p.getPower());
                        p.setAlive(false);
                        hitSomething = true;

                        if (!bac.isAlive()) {
                            SoundManager.getInstance().playEnemyDead();
                            int killPoints = state.getCurrentFire() * 10;
                            state.addScore(killPoints);

                            if (rand.nextInt(100) < 12) {
                                int roll = rand.nextInt(100);
                                Potion.Type pType;
                                if (roll < 40) {
                                    pType = Potion.Type.PERMANENT_FIRE;
                                } else if (roll < 75) {
                                    pType = Potion.Type.TEMPORARY_WAVE_DAMAGE;
                                } else {
                                    pType = Potion.Type.HEAL_ALL_CELLS;
                                }
                                state.getPotions().add(new Potion(bac.getX(), bac.getY(), pType));
                            }
                        }
                        break;
                    }
                }

                // 2. Jika tidak mengenai kuman, cek semprotan penawar ke sel terinfeksi
                if (!hitSomething) {
                    for (OrganCell cell : state.getCells()) {
                        if (cell.isAlive() && cell.isInfected() && p.collidesWith(cell)) {
                            boolean cured = cell.heal(p.getPower());
                            p.setAlive(false);

                            if (cured) {
                                state.addScore(150);
                                SoundManager.getInstance().playCellHealed();
                            }
                            break;
                        }
                    }
                }
            }
        }
    }

    private void handleWaveProgression(double deltaSeconds) {
        if (state.getEnemiesSpawned() >= state.getEnemiesToSpawn() && !state.isWaveCleared()) {
            boolean allEnemiesDead = true;
            for (Bacteria b : state.getBacteriaList()) {
                if (b.isAlive()) {
                    allEnemiesDead = false;
                    break;
                }
            }

            if (allEnemiesDead) {
                state.setWaveCleared(true);
                state.addScore(300);
                SoundManager.getInstance().playVictory();
            }
        }
    }

    private void addFloatingText(double x, double y, String text, int r, int g, int b) {
        floatingTexts.add(new FloatingText(x, y, text, 1.7, r, g, b));
    }

    private void updateFloatingTexts(double deltaSeconds) {
        java.util.Iterator<FloatingText> it = floatingTexts.iterator();
        while (it.hasNext()) {
            FloatingText ft = it.next();
            ft.y -= 26.0 * deltaSeconds; // Melayang ke atas pelan
            ft.life -= deltaSeconds;
            if (ft.life <= 0) {
                it.remove();
            }
        }
    }

    private void cleanupDeadEntities() {
        state.getBacteriaList().removeIf(b -> !b.isAlive());
        state.getProjectiles().removeIf(p -> !p.isAlive());
        state.getPotions().removeIf(pot -> !pot.isAlive());
    }

    @Override
    public void saveProgressToDatabase() {
        String username = state.getPlayer().getUsername();
        int finalLevel = state.getCurrentLevel();
        int finalScore = state.getCurrentScore();
        int finalFire = state.getCurrentFire();

        playerDAO.updateGameResult(username, finalLevel, finalScore, finalFire);
    }

    // ==========================================
    // KEYBOARD INPUT HANDLING
    // ==========================================

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // Pause / Game Over Exit
        if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_P || code == KeyEvent.VK_SPACE) {
            if (state.isGameOver()) {
                if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ESCAPE) {
                    stop();
                }
            } else {
                openPauseMenu();
            }
            return;
        }

        if (paused) return;

        PlayerHero hero = state.getHero();
        if (hero != null) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) hero.setMovingUp(true);
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) hero.setMovingDown(true);
            if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) hero.setMovingLeft(true);
            if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) hero.setMovingRight(true);
        }

        // Hotkey [Q] (dan fallback 1): Spawn Minion Pemadam
        if (code == KeyEvent.VK_Q || code == KeyEvent.VK_1 || code == KeyEvent.VK_NUMPAD1) {
            pendingSpawnHealer = true;
        }

        // Hotkey [E] (dan fallback 2): Spawn Minion Penyerang
        if (code == KeyEvent.VK_E || code == KeyEvent.VK_2 || code == KeyEvent.VK_NUMPAD2) {
            pendingSpawnFighter = true;
        }

        // Hotkey [R]: Manual Reload Peluru (2.5 detik)
        if (code == KeyEvent.VK_R) {
            pendingReload = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        PlayerHero hero = state.getHero();
        int code = e.getKeyCode();

        if (hero != null) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) hero.setMovingUp(false);
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) hero.setMovingDown(false);
            if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) hero.setMovingLeft(false);
            if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) hero.setMovingRight(false);
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    // ==========================================
    // MOUSE INPUT HANDLING
    // ==========================================

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mousePressed(MouseEvent e) {
        view.requestFocusOnCanvas();
        if (paused) return;

        // Jika wave sudah bersih, klik layar untuk memulai wave / level berikutnya
        if (state.isWaveCleared() && !state.isGameOver()) {
            pendingAdvanceWave = true;
            return;
        }

        if (!state.isGameOver()) {
            pendingShots.offer(new int[]{e.getX(), e.getY()});
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}
}
