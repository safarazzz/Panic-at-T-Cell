package view;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * GameView
 * Layar Kanvas Permainan utama untuk Panic at T-Cell! (Java Swing murni).
 * Murni lapisan View (Strict MVP): tidak meng-import atau mengakses package model sama sekali.
 * Hanya merender snapshot data dari GameViewState yang dikirimkan oleh GamePresenter.
 */
public class GameView extends JFrame implements KontrakViewGame {

    // Palet Warna Resmi
    public static final Color COLOR_BG           = new Color(0x2A, 0x1A, 0x1E); // #2A1A1E
    public static final Color COLOR_MAROON       = new Color(0x5C, 0x22, 0x30); // #5C2230
    public static final Color COLOR_ABU_KHAKI    = new Color(0x8A, 0x84, 0x78); // #8A8478
    public static final Color COLOR_KUNING_MENUA = new Color(0xD4, 0xB4, 0x83); // #D4B483
    public static final Color COLOR_SAGE_KUSAM   = new Color(0x6F, 0x8F, 0x72); // #6F8F72
    public static final Color COLOR_TEXT         = new Color(0xED, 0xE4, 0xD3); // #EDE4D3

    // Aset Gambar Arena & Karakter
    private BufferedImage bgImage;
    private BufferedImage baseCoreImage;

    // Sprite Player (4 Arah Hadap)
    private BufferedImage playerFront;
    private BufferedImage playerBack;
    private BufferedImage playerSideRight;
    private BufferedImage playerSideLeft;

    // Sprite Minion & Musuh
    private BufferedImage healerImage;
    private BufferedImage fighterImage;
    private BufferedImage enemyImage;

    // Sprite Sel Organ (4 Tahap Peradangan)
    private BufferedImage cellNormal;
    private BufferedImage cellInfeksi;
    private BufferedImage cellParah;
    private BufferedImage cellSekarat;

    // Animasi Kematian Sel (5 Frame) & Aura Status Sel
    private BufferedImage[] deathFrames;
    private BufferedImage auraDiserang;
    private BufferedImage auraSembuhkan;

    // FX & Potion
    private BufferedImage bulletImage;
    private BufferedImage sprayImage;
    private BufferedImage potionAttackImage;
    private BufferedImage potionOrbImage;
    private BufferedImage potionHealthImage;

    private volatile GameViewState renderState;
    private GameCanvas canvas;

    public GameView() {
        loadGameAssets();
        initWindow();
    }

    private void loadGameAssets() {
        try {
            bgImage = loadImage("assets/images/ui/battleground.jpg");
            if (bgImage == null) {
                bgImage = loadImage("assets/images/ui/background.png");
            }

            baseCoreImage = loadImage("assets/images/character/base_core.png");

            playerFront = loadImage("assets/images/character/player_front.png");
            playerBack = loadImage("assets/images/character/player_back.png");
            playerSideRight = loadImage("assets/images/character/player_side.png");
            playerSideLeft = loadImage("assets/images/character/player_side_2.png");

            healerImage = loadImage("assets/images/character/minion_pemadam.png");
            fighterImage = loadImage("assets/images/character/minion_attacker.png");
            enemyImage = loadImage("assets/images/character/enemy.png");

            // 4 Tahap Sel Organ
            cellNormal = loadImage("assets/images/character/normal_cell.png");
            cellInfeksi = loadImage("assets/images/character/cell_infected.png");
            cellParah = loadImage("assets/images/character/injured_cell.png");
            cellSekarat = loadImage("assets/images/character/dying_cell.png");

            deathFrames = new BufferedImage[5];
            for (int i = 1; i <= 5; i++) {
                deathFrames[i - 1] = loadImage("assets/images/character/cell_animation/death_frame_" + i + ".png");
            }
            auraDiserang = loadImage("assets/images/character/cell_animation/infected.png");
            auraSembuhkan = loadImage("assets/images/character/cell_animation/healing.png");

            bulletImage = loadImage("assets/images/fx/projectile.png");
            sprayImage = loadImage("assets/images/fx/healing_projectile.png");
            potionAttackImage = loadImage("assets/images/fx/power_up_(attack).png");
            potionOrbImage = loadImage("assets/images/fx/pickup_green_orbs.png");
            potionHealthImage = loadImage("assets/images/fx/pickup_health_plus.png");

        } catch (Exception e) {
            System.err.println("[WARN] Gagal memuat beberapa aset game: " + e.getMessage());
        }
    }

    private BufferedImage loadImage(String path) {
        try {
            File f = new File(path);
            if (f.exists()) {
                return ImageIO.read(f);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private void initWindow() {
        setTitle("Panic at T-Cell! - In Game");
        setSize(960, 680);
        setMinimumSize(new Dimension(960, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        canvas = new GameCanvas();
        add(canvas);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                canvas.requestFocusInWindow();
            }

            @Override
            public void windowActivated(WindowEvent e) {
                canvas.requestFocusInWindow();
            }
        });
    }

    @Override
    public void setPresenterListeners(KeyListener keyListener, MouseListener mouseListener) {
        this.addKeyListener(keyListener);
        canvas.addKeyListener(keyListener);
        canvas.addMouseListener(mouseListener);

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                canvas.requestFocusInWindow();
            }
        });

        canvas.setFocusable(true);
        canvas.requestFocusInWindow();
    }

    @Override
    public void requestFocusOnCanvas() {
        if (canvas != null) {
            canvas.requestFocusInWindow();
        }
    }

    @Override
    public void updateView(GameViewState renderState) {
        this.renderState = renderState;
        canvas.repaint();
    }

    @Override
    public void showPauseMenu(Runnable onResume, Runnable onSaveAndQuit) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                final boolean[] quitTriggered = {false};
                PauseDialog pauseDialog = new PauseDialog(
                    GameView.this,
                    new Runnable() {
                        @Override
                        public void run() {
                            SettingsDialog settings = new SettingsDialog(GameView.this);
                            settings.setVisible(true);
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            quitTriggered[0] = true;
                            if (onSaveAndQuit != null) {
                                onSaveAndQuit.run();
                            }
                        }
                    }
                );
                pauseDialog.setVisible(true);

                if (!quitTriggered[0] && onResume != null) {
                    onResume.run();
                }
            }
        });
    }

    /**
     * Kanvas rendering permainan dengan Graphics2D
     */
    private class GameCanvas extends JPanel {

        public GameCanvas() {
            setDoubleBuffered(true);
            setBackground(COLOR_BG);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();

            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            int width = getWidth();
            int height = getHeight();

            // 1. Gambar Background Arena
            if (bgImage != null) {
                g2d.drawImage(bgImage, 0, 0, width, height, null);
                g2d.setColor(new Color(20, 10, 14, 95));
                g2d.fillRect(0, 0, width, height);
            } else {
                g2d.setColor(COLOR_BG);
                g2d.fillRect(0, 0, width, height);
            }

            GameViewState state = renderState;
            if (state == null) {
                g2d.dispose();
                return;
            }

            // 2. Gambar Bunker Inti
            GameViewState.BunkerRender bunker = state.bunker;
            if (bunker != null) {
                int bx = (int) bunker.x;
                int by = (int) bunker.y;
                int bw = bunker.width;
                int bh = bunker.height;

                double pulse = Math.sin(System.currentTimeMillis() * 0.003);
                int glowRadius = (int) (6 + pulse * 3);
                g2d.setColor(new Color(212, 180, 131, 80));
                g2d.setStroke(new BasicStroke(2.5f));
                g2d.drawOval(bx - glowRadius, by - glowRadius, bw + (glowRadius * 2), bh + (glowRadius * 2));

                if (baseCoreImage != null) {
                    g2d.drawImage(baseCoreImage, bx, by, bw, bh, null);
                } else {
                    g2d.setColor(new Color(92, 34, 48, 220));
                    g2d.fillOval(bx, by, bw, bh);
                    g2d.setColor(COLOR_KUNING_MENUA);
                    g2d.setStroke(new BasicStroke(2f));
                    g2d.drawOval(bx, by, bw, bh);
                }

                g2d.setFont(MenuView.fontHud != null ? MenuView.fontHud.deriveFont(11f) : new Font("SansSerif", Font.BOLD, 10));
                g2d.setColor(COLOR_TEXT);
                String bText = "LYMPH CORE";
                int strW = g2d.getFontMetrics().stringWidth(bText);
                g2d.drawString(bText, (int) bunker.centerX - strW / 2, by + bh + 14);
            }

            // 3. Gambar Sel Organ Tubuh (4 Tahap Sprite & Animasi Kematian)
            for (GameViewState.CellRender cell : state.cells) {
                int cx = (int) cell.x;
                int cy = (int) cell.y;
                int cw = cell.width;
                int ch = cell.height;

                if (cell.healthy) {
                    if (cellNormal != null) {
                        g2d.drawImage(cellNormal, cx, cy, cw, ch, null);
                    } else {
                        g2d.setColor(COLOR_SAGE_KUSAM);
                        g2d.fillOval(cx, cy, cw, ch);
                    }

                } else if (cell.infected) {
                    int alpha = 110 + (int) (40 * Math.sin(System.currentTimeMillis() * 0.009));
                    g2d.setColor(new Color(255, 23, 68, Math.max(0, Math.min(255, alpha))));
                    g2d.fillOval(cx - 5, cy - 5, cw + 10, ch + 10);

                    double progress = cell.infectionProgress;
                    if (progress > 0.66) {
                        if (cellInfeksi != null) g2d.drawImage(cellInfeksi, cx, cy, cw, ch, null);
                        else { g2d.setColor(new Color(230, 120, 50)); g2d.fillOval(cx, cy, cw, ch); }
                    } else if (progress > 0.33) {
                        if (cellParah != null) g2d.drawImage(cellParah, cx, cy, cw, ch, null);
                        else { g2d.setColor(new Color(210, 45, 60)); g2d.fillOval(cx, cy, cw, ch); }
                    } else {
                        if (cellSekarat != null) g2d.drawImage(cellSekarat, cx, cy, cw, ch, null);
                        else { g2d.setColor(new Color(150, 20, 30)); g2d.fillOval(cx, cy, cw, ch); }
                    }

                } else if (cell.dead) {
                    int frameIdx = cell.deathFrameIndex;
                    BufferedImage df = (deathFrames != null && frameIdx >= 0 && frameIdx < deathFrames.length) ? deathFrames[frameIdx] : null;

                    if (df != null) {
                        g2d.drawImage(df, cx, cy, cw, ch, null);
                    } else {
                        g2d.setColor(new Color(60, 45, 50, 220));
                        g2d.fillOval(cx, cy, cw, ch);
                    }
                }

                // Efek Aura Fading Halus (siklus 2 detik: ~1 detik menyala terang, memudar ke off, lalu menyala lagi)
                // Prioritas: jika diserang & disembuhkan bersamaan, tampilkan aura diserang saja (tanpa hijau-hijau)
                if (!cell.dead && (cell.beingAttacked || cell.beingHealed)) {
                    double phase = (System.currentTimeMillis() % 2000) / 2000.0;
                    float fadeAlpha = (float) Math.max(0.0, Math.min(1.0, 0.55 * (1.0 - Math.cos(phase * 2.0 * Math.PI))));
                    if (fadeAlpha > 0.02f) {
                        Graphics2D gAura = (Graphics2D) g2d.create();
                        gAura.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeAlpha));
                        if (cell.beingAttacked && auraDiserang != null) {
                            gAura.drawImage(auraDiserang, cx - 8, cy - 8, cw + 16, ch + 16, null);
                        } else if (cell.beingHealed && auraSembuhkan != null) {
                            gAura.drawImage(auraSembuhkan, cx - 8, cy - 8, cw + 16, ch + 16, null);
                        }
                        gAura.dispose();
                    }
                }
            }

            // 4. Gambar Potions / Power-Up
            for (GameViewState.PotionRender pot : state.potions) {
                int px = (int) pot.x;
                int py = (int) pot.y;

                if ("PERMANENT_FIRE".equals(pot.type)) {
                    if (potionAttackImage != null) g2d.drawImage(potionAttackImage, px, py, 26, 26, null);
                    else { g2d.setColor(COLOR_KUNING_MENUA); g2d.fillOval(px, py, 22, 22); }
                } else if ("HEAL_ALL_CELLS".equals(pot.type)) {
                    // Aura hijau lembut untuk power-up penyembuh seluruh sel
                    g2d.setColor(new Color(0, 230, 118, 90));
                    g2d.fillOval(px - 3, py - 3, 32, 32);
                    if (potionHealthImage != null) g2d.drawImage(potionHealthImage, px, py, 26, 26, null);
                    else { g2d.setColor(new Color(0, 230, 118)); g2d.fillOval(px, py, 22, 22); }
                } else {
                    if (potionOrbImage != null) g2d.drawImage(potionOrbImage, px, py, 26, 26, null);
                    else { g2d.setColor(COLOR_SAGE_KUSAM); g2d.fillOval(px, py, 22, 22); }
                }
            }

            // 5. Gambar Minion Pemadam
            for (GameViewState.EntityRender healer : state.healers) {
                int hx = (int) healer.x;
                int hy = (int) healer.y;
                if (healerImage != null) g2d.drawImage(healerImage, hx, hy, 36, 36, null);
                else { g2d.setColor(new Color(0, 230, 118)); g2d.fillOval(hx, hy, 32, 32); }
            }

            // 6. Gambar Minion Penyerang
            for (GameViewState.EntityRender fighter : state.fighters) {
                int fx = (int) fighter.x;
                int fy = (int) fighter.y;
                if (fighterImage != null) g2d.drawImage(fighterImage, fx, fy, 36, 36, null);
                else { g2d.setColor(new Color(255, 145, 0)); g2d.fillOval(fx, fy, 32, 32); }
            }

            // 7. Gambar Musuh
            for (GameViewState.EnemyRender bac : state.enemies) {
                int bx = (int) bac.x;
                int by = (int) bac.y;
                if (enemyImage != null) g2d.drawImage(enemyImage, bx, by, 34, 34, null);
                else { g2d.setColor(new Color(255, 61, 0)); g2d.fillOval(bx, by, 32, 32); }

                int barW = 28;
                int barH = 4;
                int barX = (int) bac.centerX - barW / 2;
                int barY = by - 6;
                double hpRatio = bac.maxHp > 0 ? (double) bac.hp / bac.maxHp : 0;
                g2d.setColor(new Color(35, 12, 18, 210));
                g2d.fillRect(barX, barY, barW, barH);
                g2d.setColor(new Color(220, 53, 69));
                g2d.fillRect(barX, barY, (int) (barW * hpRatio), barH);
            }

            // 8. Gambar Proyektil
            for (GameViewState.ProjectileRender p : state.projectiles) {
                int px = (int) p.x;
                int py = (int) p.y;
                if (p.antibody) {
                    if (bulletImage != null) g2d.drawImage(bulletImage, px, py, 14, 14, null);
                    else { g2d.setColor(new Color(255, 170, 0)); g2d.fillOval(px, py, 10, 10); }
                } else {
                    if (sprayImage != null) g2d.drawImage(sprayImage, px, py, 16, 16, null);
                    else { g2d.setColor(new Color(0, 230, 118, 190)); g2d.fillOval(px, py, 14, 14); }
                }
            }

            // 9. Gambar Player Hero (4 Arah Gerak)
            GameViewState.HeroRender hero = state.hero;
            if (hero != null && hero.alive) {
                int hx = (int) hero.x;
                int hy = (int) hero.y;
                int hw = hero.width;
                int hh = hero.height;

                g2d.setColor(new Color(212, 180, 131, 130));
                g2d.setStroke(new BasicStroke(1.8f));
                g2d.drawOval(hx - 4, hy - 4, hw + 8, hh + 8);

                BufferedImage heroSprite = playerFront;
                if ("UP".equals(hero.facing) && playerBack != null) {
                    heroSprite = playerBack;
                } else if ("RIGHT".equals(hero.facing) && playerSideRight != null) {
                    heroSprite = playerSideRight;
                } else if ("LEFT".equals(hero.facing) && playerSideLeft != null) {
                    heroSprite = playerSideLeft;
                }

                if (heroSprite != null) g2d.drawImage(heroSprite, hx, hy, hw, hh, null);
                else { g2d.setColor(COLOR_KUNING_MENUA); g2d.fillOval(hx, hy, hw, hh); }
            }

            // 10. Render HUD Bar Atas
            renderHUD(g2d, width, state);

            // 11. Render Indikator Loading Spawn Minion di Pojok Kiri Bawah
            renderSpawnerIndicators(g2d, height, state);

            // 12. Banner Game Over, Wave Starting (Istirahat 2s), atau Wave Cleared
            if (state.gameOver) {
                renderGameOverOverlay(g2d, width, height);
            } else if (state.waveStarting) {
                renderWaveStartingOverlay(g2d, width, height, state.waveNumber);
            } else if (state.waveCleared) {
                renderWaveClearedOverlay(g2d, width, height);
            }

            g2d.dispose();
        }

        private void renderHUD(Graphics2D g2d, int width, GameViewState state) {
            int hudH = 55;
            g2d.setColor(new Color(35, 18, 24, 235));
            g2d.fillRect(0, 0, width, hudH);
            g2d.setColor(COLOR_MAROON);
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawLine(0, hudH, width, hudH);

            Font hudFont = MenuView.fontHud != null ? MenuView.fontHud.deriveFont(14f) : new Font("SansSerif", Font.BOLD, 13);
            g2d.setFont(hudFont);

            g2d.setColor(COLOR_KUNING_MENUA);
            g2d.drawString("AGEN: " + state.playerUsername, 20, 24);
            g2d.setColor(COLOR_TEXT);
            g2d.drawString("LEVEL: " + state.currentLevel + "  |  WAVE: " + state.waveNumber, 20, 44);

            String cellStatus = "SEL SEHAT: " + (state.aliveCellsCount - state.infectedCellsCount) + " / " + state.totalCellsCount;
            int centerX = width / 2;

            if (state.infectedCellsCount > 0) {
                g2d.setColor(new Color(255, 60, 80));
                cellStatus += "  (RADANG: " + state.infectedCellsCount + ")";
            } else {
                g2d.setColor(COLOR_SAGE_KUSAM);
            }
            int cellW = g2d.getFontMetrics().stringWidth(cellStatus);
            g2d.drawString(cellStatus, centerX - cellW / 2, 34);

            // Kanan: Skor & Kapasitas Peluru (Fire) / Status Reload
            g2d.setColor(COLOR_TEXT);
            String scoreText = "SKOR: " + state.currentScore;
            String ammoText = state.reloading
                    ? String.format("RELOAD: %.1fs", state.reloadTimer)
                    : "PELURU: " + state.currentAmmo + " / " + state.maxAmmo;
            int scoreW = g2d.getFontMetrics().stringWidth(scoreText);
            int ammoW = g2d.getFontMetrics().stringWidth(ammoText);
            int rightX = width - Math.max(scoreW, ammoW) - 25;

            g2d.drawString(scoreText, rightX, 24);
            g2d.setColor(state.reloading ? new Color(255, 110, 90) : COLOR_KUNING_MENUA);
            g2d.drawString(ammoText, rightX, 44);
        }

        private void renderSpawnerIndicators(Graphics2D g2d, int height, GameViewState state) {
            int cardW = 54;
            int cardH = 54;
            int startX = 16;
            int cardY = height - cardH - 16;

            // Card 1: Minion Pemadam [Q]
            drawMinionSpawnCard(
                g2d, startX, cardY, cardW, cardH,
                healerImage, "Q",
                state.canSpawnHealer, state.healerCooldown, 3.0,
                COLOR_SAGE_KUSAM
            );

            // Card 2: Minion Penyerang [E]
            drawMinionSpawnCard(
                g2d, startX + cardW + 10, cardY, cardW, cardH,
                fighterImage, "E",
                state.canSpawnFighter, state.fighterCooldown, 3.0,
                COLOR_KUNING_MENUA
            );
        }

        private void drawMinionSpawnCard(Graphics2D g2d, int x, int y, int w, int h,
                                         BufferedImage icon, String keyLabel,
                                         boolean ready, double cooldown, double maxCooldown,
                                         Color accentColor) {
            // Latar belakang kartu semi-transparan
            g2d.setColor(new Color(28, 15, 20, 210));
            g2d.fillRoundRect(x, y, w, h, 10, 10);

            // Ikon Minion di tengah
            if (icon != null) {
                Graphics2D gIcon = (Graphics2D) g2d.create();
                if (!ready) {
                    gIcon.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.40f));
                }
                gIcon.drawImage(icon, x + (w - 30) / 2, y + 8, 30, 30, null);
                gIcon.dispose();
            }

            // Loading fill dari bawah ke atas saat cooldown aktif
            if (!ready && maxCooldown > 0) {
                double progress = Math.max(0.0, Math.min(1.0, 1.0 - (cooldown / maxCooldown)));
                int barW = w - 10;
                int barH = 5;
                int barX = x + 5;
                int barY = y + h - 9;

                g2d.setColor(new Color(15, 8, 12, 220));
                g2d.fillRoundRect(barX, barY, barW, barH, 3, 3);

                g2d.setColor(accentColor);
                g2d.fillRoundRect(barX, barY, (int) (barW * progress), barH, 3, 3);
            } else {
                // Garis penuh saat sudah siap spawn
                g2d.setColor(accentColor);
                g2d.fillRoundRect(x + 5, y + h - 9, w - 10, 5, 3, 3);
            }

            // Border kartu (menyala saat siap, redup saat loading)
            g2d.setColor(ready ? accentColor : new Color(138, 132, 120, 140));
            g2d.setStroke(new BasicStroke(ready ? 2.0f : 1.2f));
            g2d.drawRoundRect(x, y, w, h, 10, 10);

            // Badge huruf hotkey kecil di pojok kiri atas kartu
            g2d.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(10f) : new Font("SansSerif", Font.BOLD, 10));
            g2d.setColor(ready ? COLOR_TEXT : COLOR_ABU_KHAKI);
            g2d.drawString(keyLabel, x + 6, y + 13);
        }

        private void renderGameOverOverlay(Graphics2D g2d, int width, int height) {
            g2d.setColor(new Color(15, 5, 8, 220));
            g2d.fillRect(0, 0, width, height);

            g2d.setFont(MenuView.fontTitleLarge != null ? MenuView.fontTitleLarge.deriveFont(42f) : new Font("SansSerif", Font.BOLD, 38));
            g2d.setColor(new Color(255, 23, 68));
            String title = "GAME OVER";
            int tW = g2d.getFontMetrics().stringWidth(title);
            g2d.drawString(title, width / 2 - tW / 2, height / 2 - 30);

            g2d.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(16f) : new Font("SansSerif", Font.BOLD, 15));
            g2d.setColor(COLOR_TEXT);
            String sub = "Seluruh sel tubuh telah mati nekrosis terkena racun!";
            int sW = g2d.getFontMetrics().stringWidth(sub);
            g2d.drawString(sub, width / 2 - sW / 2, height / 2 + 10);

            g2d.setColor(COLOR_KUNING_MENUA);
            String hint = "Tekan [SPACE] untuk menyimpan hasil dan kembali ke menu.";
            int hW = g2d.getFontMetrics().stringWidth(hint);
            g2d.drawString(hint, width / 2 - hW / 2, height / 2 + 45);
        }

        private void renderWaveStartingOverlay(Graphics2D g2d, int width, int height, int waveNumber) {
            g2d.setColor(new Color(25, 20, 32, 165));
            g2d.fillRect(0, height / 2 - 50, width, 100);

            g2d.setFont(MenuView.fontTitleLarge != null ? MenuView.fontTitleLarge.deriveFont(30f) : new Font("SansSerif", Font.BOLD, 26));
            g2d.setColor(COLOR_KUNING_MENUA);
            String title = "WAVE " + waveNumber + " - BERSIAP!";
            int tW = g2d.getFontMetrics().stringWidth(title);
            g2d.drawString(title, width / 2 - tW / 2, height / 2);

            g2d.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(14f) : new Font("SansSerif", Font.BOLD, 13));
            g2d.setColor(COLOR_TEXT);
            String sub = "Musuh akan segera datang...";
            int sW = g2d.getFontMetrics().stringWidth(sub);
            g2d.drawString(sub, width / 2 - sW / 2, height / 2 + 30);
        }

        private void renderWaveClearedOverlay(Graphics2D g2d, int width, int height) {
            g2d.setColor(new Color(20, 35, 25, 170));
            g2d.fillRect(0, height / 2 - 50, width, 100);

            g2d.setFont(MenuView.fontTitleLarge != null ? MenuView.fontTitleLarge.deriveFont(32f) : new Font("SansSerif", Font.BOLD, 28));
            g2d.setColor(COLOR_SAGE_KUSAM);
            String title = "WAVE BERSIH!";
            int tW = g2d.getFontMetrics().stringWidth(title);
            g2d.drawString(title, width / 2 - tW / 2, height / 2);

            g2d.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(14f) : new Font("SansSerif", Font.BOLD, 13));
            g2d.setColor(COLOR_TEXT);
            String sub = "Klik layar untuk melanjutkan ke gelombang berikutnya...";
            int sW = g2d.getFontMetrics().stringWidth(sub);
            g2d.drawString(sub, width / 2 - sW / 2, height / 2 + 30);
        }
    }
}
