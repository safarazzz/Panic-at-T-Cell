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

    // Sprite Player (4 Arah Hadap + Frame Jalan)
    private BufferedImage playerFront;
    private BufferedImage playerFront2;
    private BufferedImage playerBack;
    private BufferedImage playerSideRight;
    private BufferedImage playerSideLeft;

    // Sprite Minion & Musuh (3 Variasi Tipe)
    private BufferedImage healerImage;
    private BufferedImage fighterImage;
    private BufferedImage enemyNormalImage;
    private BufferedImage enemySwiftImage;
    private BufferedImage enemyTankImage;
    private BufferedImage enemyNormalFlash;
    private BufferedImage enemySwiftFlash;
    private BufferedImage enemyTankFlash;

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
    private Runnable onRetryAction;
    private Runnable onBackToMenuAction;
    private Rectangle retryButtonBounds;
    private Rectangle menuButtonBounds;
    private Point hoverPoint;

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

            playerFront = loadImage("assets/images/character/mc_animation/player_front.png");
            playerFront2 = loadImage("assets/images/character/mc_animation/player_front_2.png");
            playerBack = loadImage("assets/images/character/mc_animation/player_back.png");
            playerSideRight = loadImage("assets/images/character/mc_animation/player_side.png");
            playerSideLeft = loadImage("assets/images/character/mc_animation/player_side_2.png");

            healerImage = loadImage("assets/images/character/minion_pemadam.png");
            fighterImage = loadImage("assets/images/character/minion_attacker.png");
            enemyNormalImage = loadImage("assets/images/character/enemy/normal.png");
            enemySwiftImage = loadImage("assets/images/character/enemy/swift.png");
            enemyTankImage = loadImage("assets/images/character/enemy/tank.png");
            enemyNormalFlash = createWhiteSilhouette(enemyNormalImage);
            enemySwiftFlash = createWhiteSilhouette(enemySwiftImage);
            enemyTankFlash = createWhiteSilhouette(enemyTankImage);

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

    /**
     * Membuat siluet putih persis mengikuti bentuk piksel sprite (untuk efek hit flash)
     */
    private BufferedImage createWhiteSilhouette(BufferedImage src) {
        if (src == null) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int alpha = (argb >>> 24) & 0xFF;
                if (alpha > 0) {
                    out.setRGB(x, y, (alpha << 24) | 0x00FFFFFF);
                }
            }
        }
        return out;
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
                GameViewState state = renderState;
                if (state != null && state.gameOver) {
                    Point p = e.getPoint();
                    if (retryButtonBounds != null && retryButtonBounds.contains(p)) {
                        if (onRetryAction != null) onRetryAction.run();
                    } else if (menuButtonBounds != null && menuButtonBounds.contains(p)) {
                        if (onBackToMenuAction != null) onBackToMenuAction.run();
                    }
                }
            }
        });

        canvas.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hoverPoint = e.getPoint();
                GameViewState state = renderState;
                if (state != null && state.gameOver) {
                    boolean overBtn = (retryButtonBounds != null && retryButtonBounds.contains(hoverPoint))
                            || (menuButtonBounds != null && menuButtonBounds.contains(hoverPoint));
                    canvas.setCursor(overBtn ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                } else {
                    canvas.setCursor(Cursor.getDefaultCursor());
                }
            }
        });

        canvas.setFocusable(true);
        canvas.requestFocusInWindow();
    }

    @Override
    public void setGameOverActions(Runnable onRetry, Runnable onBackToMenu) {
        this.onRetryAction = onRetry;
        this.onBackToMenuAction = onBackToMenu;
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

            // 2. Gambar Bunker Inti (Animasi Heartbeat Pulse + Spawn Ripple)
            GameViewState.BunkerRender bunker = state.bunker;
            if (bunker != null) {
                long nowMs = System.currentTimeMillis();
                int bx = (int) bunker.x;
                int by = (int) bunker.y;
                int bw = bunker.width;
                int bh = bunker.height;

                // Spawn Ripple saat minion baru muncul
                if (state.bunkerRippleActive) {
                    int rippleR = (int) (bw * 0.5 + state.bunkerRippleProgress * 46.0);
                    int rippleAlpha = Math.max(0, Math.min(255, (int) ((1.0 - state.bunkerRippleProgress) * 190)));
                    g2d.setColor(new Color(212, 180, 131, rippleAlpha));
                    g2d.setStroke(new BasicStroke(2.4f));
                    g2d.drawOval((int) bunker.centerX - rippleR, (int) bunker.centerY - rippleR, rippleR * 2, rippleR * 2);
                }

                // Heartbeat pulse
                double beat = Math.pow(Math.abs(Math.sin(nowMs * 0.0032)), 4);
                double scale = 1.0 + (beat * 0.07);
                int drawW = (int) Math.round(bw * scale);
                int drawH = (int) Math.round(bh * scale);
                int drawX = (int) bunker.centerX - (drawW / 2);
                int drawY = (int) bunker.centerY - (drawH / 2);

                int glowRadius = (int) (6 + beat * 6);
                g2d.setColor(new Color(212, 180, 131, 80));
                g2d.setStroke(new BasicStroke(2.5f));
                g2d.drawOval(bx - glowRadius, by - glowRadius, bw + (glowRadius * 2), bh + (glowRadius * 2));

                if (baseCoreImage != null) {
                    g2d.drawImage(baseCoreImage, drawX, drawY, drawW, drawH, null);
                } else {
                    g2d.setColor(new Color(92, 34, 48, 220));
                    g2d.fillOval(drawX, drawY, drawW, drawH);
                    g2d.setColor(COLOR_KUNING_MENUA);
                    g2d.setStroke(new BasicStroke(2f));
                    g2d.drawOval(drawX, drawY, drawW, drawH);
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
                    // Efek khusus Power-Up langka: mengambang + cincin gelombang berdenyut + aura berkedip
                    long nowMs = System.currentTimeMillis();
                    int bobY = py + (int) Math.round(Math.sin(nowMs * 0.006) * 3.0);

                    double ringPhase = (nowMs % 1100) / 1100.0;
                    int ringR = 14 + (int) (ringPhase * 16);
                    int ringAlpha = Math.max(0, Math.min(255, (int) ((1.0 - ringPhase) * 120)));
                    g2d.setColor(new Color(170, 235, 195, ringAlpha));
                    g2d.setStroke(new BasicStroke(1.8f));
                    g2d.drawOval((px + 13) - ringR, (bobY + 13) - ringR, ringR * 2, ringR * 2);

                    int glowAlpha = 25 + (int) (40 * Math.abs(Math.sin(nowMs * 0.008)));
                    g2d.setColor(new Color(195, 240, 210, glowAlpha));
                    g2d.fillOval(px - 5, bobY - 5, 36, 36);

                    if (potionHealthImage != null) g2d.drawImage(potionHealthImage, px - 2, bobY - 2, 30, 30, null);
                    else { g2d.setColor(new Color(0, 230, 118)); g2d.fillOval(px, bobY, 26, 26); }
                } else {
                    if (potionOrbImage != null) g2d.drawImage(potionOrbImage, px, py, 26, 26, null);
                    else { g2d.setColor(COLOR_SAGE_KUSAM); g2d.fillOval(px, py, 22, 22); }
                }
            }

            // 5. Gambar Minion Pemadam (Cincin Piksel 8-bit Sage + Partikel Semprot Piksel + Hover Bobbing)
            long nowMs = System.currentTimeMillis();
            for (GameViewState.EntityRender healer : state.healers) {
                double phase = (healer.x * 0.07 + healer.y * 0.05);
                int hx = (int) healer.x;
                int hy = (int) Math.round(healer.y + Math.sin(nowMs * 0.006 + phase) * 2.5);

                // Partikel kotak piksel 8-bit menuju sel yang sedang disembuhkan
                if (healer.acting) {
                    drawPixelSprayParticles(g2d, hx + 18, hy + 18, (int) healer.targetX, (int) healer.targetY, nowMs);
                }

                // Cincin identitas tim 8-bit di bawah kaki (Sage)
                drawPixelRing(g2d, hx + 2, hy + 25, 32, 11, new Color(111, 143, 114, 70), new Color(111, 143, 114, 210));

                if (healerImage != null) g2d.drawImage(healerImage, hx, hy, 36, 36, null);
                else { g2d.setColor(new Color(0, 230, 118)); g2d.fillRect(hx, hy, 32, 32); }
            }

            // 6. Gambar Minion Penyerang (Cincin Piksel 8-bit Emas + Hover Bobbing)
            for (GameViewState.EntityRender fighter : state.fighters) {
                double phase = (fighter.x * 0.07 + fighter.y * 0.05);
                int fx = (int) fighter.x;
                int fy = (int) Math.round(fighter.y + Math.sin(nowMs * 0.006 + phase) * 2.5);

                // Cincin identitas tim 8-bit di bawah kaki (Kuning Emas)
                drawPixelRing(g2d, fx + 2, fy + 25, 32, 11, new Color(212, 180, 131, 70), new Color(212, 180, 131, 210));

                if (fighterImage != null) g2d.drawImage(fighterImage, fx, fy, 36, 36, null);
                else { g2d.setColor(new Color(255, 145, 0)); g2d.fillRect(fx, fy, 32, 32); }
            }

            // 7. Gambar Musuh (Cincin Piksel 8-bit Merah Racun + 3 Variasi Tipe + Partikel Racun Piksel + Hit Flash)
            for (GameViewState.EnemyRender bac : state.enemies) {
                int baseW = bac.width > 0 ? bac.width : 34;
                int baseH = bac.height > 0 ? bac.height : 34;
                int dw = baseW;
                int dh = baseH;
                double wobble = 0;

                if (!bac.attacking) {
                    double phase = (bac.x * 0.05 + bac.y * 0.08);
                    double squish = Math.sin(nowMs * 0.007 + phase) * 0.03;
                    wobble = Math.sin(nowMs * 0.005 + phase) * Math.toRadians(3.5);
                    dw = (int) Math.round(baseW * (1.0 + squish));
                    dh = (int) Math.round(baseH * (1.0 - squish));
                }

                int bx = (int) bac.x;
                int by = (int) bac.y;
                double cx = bx + (baseW / 2.0);
                double cy = by + (baseH / 2.0);

                // Cincin identitas musuh 8-bit di bawah badan (Merah Racun)
                drawPixelRing(g2d, bx + 1, by + baseH - 10, baseW - 2, 11, new Color(220, 53, 69, 75), new Color(220, 53, 69, 215));

                // Percikan kotak piksel racun ungu-merah saat menempel menyerang sel
                if (bac.attacking) {
                    drawPixelToxinParticles(g2d, bx, by, baseW, baseH, nowMs);
                }

                BufferedImage sprEnemy = enemyNormalImage;
                BufferedImage sprFlash = enemyNormalFlash;
                if ("SWIFT".equals(bac.type)) {
                    if (enemySwiftImage != null) sprEnemy = enemySwiftImage;
                    if (enemySwiftFlash != null) sprFlash = enemySwiftFlash;
                } else if ("TANK".equals(bac.type)) {
                    if (enemyTankImage != null) sprEnemy = enemyTankImage;
                    if (enemyTankFlash != null) sprFlash = enemyTankFlash;
                }

                Graphics2D gEnemy = (Graphics2D) g2d.create();
                if (wobble != 0) {
                    gEnemy.rotate(wobble, cx, cy);
                }
                int drawX = (int) (cx - dw / 2.0);
                int drawY = (int) (cy - dh / 2.0);

                if (sprEnemy != null) {
                    gEnemy.drawImage(sprEnemy, drawX, drawY, dw, dh, null);
                } else {
                    gEnemy.setColor(new Color(255, 61, 0));
                    gEnemy.fillOval(drawX, drawY, dw, dh);
                }
                if (bac.hitFlashing) {
                    if (sprFlash != null) {
                        gEnemy.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
                        gEnemy.drawImage(sprFlash, drawX, drawY, dw, dh, null);
                    } else {
                        gEnemy.setColor(new Color(255, 255, 255, 165));
                        gEnemy.fillOval(drawX, drawY, dw, dh);
                    }
                }
                gEnemy.dispose();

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

            // 9. Gambar Player Hero (Walk Bounce + 2-Frame Kaki Buka/Tutup + Flip Kanan + Idle Breathing)
            GameViewState.HeroRender hero = state.hero;
            if (hero != null && hero.alive) {
                int hx = (int) hero.x;
                int hy = (int) hero.y;
                int hw = hero.width;
                int hh = hero.height;
                double heroCx = hx + hw / 2.0;
                double heroCy = hy + hh / 2.0;

                // Cincin identitas komandan 8-bit di bawah kaki
                drawPixelRing(g2d, hx + 2, hy + hh - 9, hw - 4, 11, new Color(212, 180, 131, 65), new Color(212, 180, 131, 210));

                // Pilih sprite berdasarkan arah & animasi langkah kaki
                BufferedImage heroSprite = playerFront;
                boolean flipHorizontal = false;
                boolean stepFrame2 = hero.moving && ((nowMs / 140) % 2 == 1);

                if ("UP".equals(hero.facing) && playerBack != null) {
                    heroSprite = playerBack;
                    // Saat berjalan ke atas, flip horizontal bolak-balik untuk animasi langkah
                    flipHorizontal = stepFrame2;
                } else if ("LEFT".equals(hero.facing) || "RIGHT".equals(hero.facing)) {
                    if (stepFrame2 && playerSideLeft != null) {
                        heroSprite = playerSideLeft;
                    } else if (playerSideRight != null) {
                        heroSprite = playerSideRight;
                    }
                    // Kedua sprite menghadap kiri secara bawaan; balik horizontal jika berjalan ke kanan
                    flipHorizontal = "RIGHT".equals(hero.facing);
                } else {
                    // Menghadap depan (DOWN): bergantian player_front & player_front_2 saat berjalan
                    if (stepFrame2 && playerFront2 != null) {
                        heroSprite = playerFront2;
                    }
                }

                double drawW = hw;
                double drawH = hh;
                double bounceY = 0;
                double tiltAngle = 0;

                if (hero.moving) {
                    bounceY = -Math.abs(Math.sin(nowMs * 0.014)) * 3.0;
                    tiltAngle = Math.sin(nowMs * 0.014) * Math.toRadians(5);
                } else {
                    // Idle breathing halus
                    double breath = Math.sin(nowMs * 0.004);
                    drawW = hw * (1.0 - breath * 0.015);
                    drawH = hh * (1.0 + breath * 0.03);
                }

                Graphics2D gHero = (Graphics2D) g2d.create();
                gHero.translate(heroCx, heroCy + bounceY);
                if (tiltAngle != 0) {
                    gHero.rotate(tiltAngle);
                }
                if (flipHorizontal) {
                    gHero.scale(-1, 1);
                }
                int dx = (int) Math.round(-drawW / 2.0);
                int dy = (int) Math.round(-drawH / 2.0);
                int dw = (int) Math.round(drawW);
                int dh = (int) Math.round(drawH);

                if (heroSprite != null) gHero.drawImage(heroSprite, dx, dy, dw, dh, null);
                else { gHero.setColor(COLOR_KUNING_MENUA); gHero.fillOval(dx, dy, dw, dh); }
                gHero.dispose();
            }

            // 10. Render Efek Shockwave & Screen Flash Power-Up HEAL_ALL_CELLS
            if (state.healWaveActive) {
                int r = (int) state.healWaveRadius;
                int waveAlpha = Math.max(0, Math.min(255, (int) (state.healWaveAlpha * 125)));
                g2d.setColor(new Color(175, 235, 195, waveAlpha));
                g2d.setStroke(new BasicStroke(3.0f));
                g2d.drawOval((int) state.healWaveX - r, (int) state.healWaveY - r, r * 2, r * 2);

                int innerR = (int) (r * 0.72);
                int innerAlpha = Math.max(0, Math.min(255, (int) (state.healWaveAlpha * 75)));
                g2d.setColor(new Color(225, 245, 230, innerAlpha));
                g2d.setStroke(new BasicStroke(1.6f));
                g2d.drawOval((int) state.healWaveX - innerR, (int) state.healWaveY - innerR, innerR * 2, innerR * 2);
            }
            if (state.healFlashAlpha > 0.01f) {
                int flashAlpha = Math.max(0, Math.min(255, (int) (state.healFlashAlpha * 255)));
                g2d.setColor(new Color(185, 235, 200, flashAlpha));
                g2d.fillRect(0, 0, width, height);
            }

            // 11. Render Teks Info Power-Up Melayang (Font HUD + Fading)
            renderFloatingTexts(g2d, state);

            // 11. Render HUD Bar Atas
            renderHUD(g2d, width, state);

            // 12. Render Indikator Loading Spawn Minion di Pojok Kiri Bawah
            renderSpawnerIndicators(g2d, height, state);

            // 13. Banner Game Over, Wave Starting (Istirahat 2s), atau Wave Cleared / Level Complete
            if (state.gameOver) {
                renderGameOverOverlay(g2d, width, height);
            } else if (state.waveStarting) {
                renderWaveStartingOverlay(g2d, width, height, state.waveNumber);
            } else if (state.waveCleared) {
                renderWaveClearedOverlay(g2d, width, height, state);
            }

            g2d.dispose();
        }

        /**
         * Menggambar cincin identitas bergaya 8-bit stepped-pixel tanpa antialiasing halus
         */
        private void drawPixelRing(Graphics2D g2d, int x, int y, int w, int h, Color fill, Color border) {
            Graphics2D gp = (Graphics2D) g2d.create();
            gp.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            // Isi piksel bertangga di dalam
            gp.setColor(fill);
            gp.fillRect(x + 4, y + 2, Math.max(2, w - 8), Math.max(2, h - 4));
            gp.fillRect(x + 2, y + 4, Math.max(2, w - 4), Math.max(2, h - 8));

            // Garis tepi piksel bertangga (tebal 2px)
            gp.setColor(border);
            gp.fillRect(x + 6, y, Math.max(2, w - 12), 2);             // Atas
            gp.fillRect(x + 6, y + h - 2, Math.max(2, w - 12), 2);     // Bawah
            gp.fillRect(x + 2, y + 2, 4, 2);                           // Sudut kiri atas
            gp.fillRect(x + w - 6, y + 2, 4, 2);                       // Sudut kanan atas
            gp.fillRect(x + 2, y + h - 4, 4, 2);                       // Sudut kiri bawah
            gp.fillRect(x + w - 6, y + h - 4, 4, 2);                   // Sudut kanan bawah
            gp.fillRect(x, y + 4, 2, Math.max(2, h - 8));              // Sisi kiri
            gp.fillRect(x + w - 2, y + 4, 2, Math.max(2, h - 8));      // Sisi kanan

            gp.dispose();
        }

        /**
         * Menggambar deretan partikel kotak piksel 8-bit untuk efek semprotan Minion Pemadam
         */
        private void drawPixelSprayParticles(Graphics2D g2d, int x1, int y1, int x2, int y2, long nowMs) {
            Graphics2D gp = (Graphics2D) g2d.create();
            gp.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            double baseT = (nowMs % 600) / 600.0;
            for (int i = 0; i < 5; i++) {
                double t = (baseT + i * 0.2) % 1.0;
                int px = (int) Math.round(x1 + (x2 - x1) * t) - 2;
                int py = (int) Math.round(y1 + (y2 - y1) * t) - 2;
                int alpha = 135 + (int) (95 * (1.0 - Math.abs(t - 0.5) * 2.0));
                gp.setColor(new Color(145, 230, 180, Math.max(0, Math.min(255, alpha))));
                gp.fillRect(px, py, 4, 4);
            }
            gp.dispose();
        }

        /**
         * Menggambar percikan partikel kotak piksel 8-bit saat musuh menginfeksi sel
         */
        private void drawPixelToxinParticles(Graphics2D g2d, int bx, int by, int bw, int bh, long nowMs) {
            Graphics2D gp = (Graphics2D) g2d.create();
            gp.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            for (int i = 0; i < 4; i++) {
                double t = ((nowMs + i * 230L) % 900) / 900.0;
                int px = bx + 4 + ((i * 9) % Math.max(8, bw - 8));
                int py = by + (bh / 2) - (int) (t * 16.0);
                int alpha = Math.max(0, Math.min(255, (int) ((1.0 - t) * 210)));
                gp.setColor(i % 2 == 0 ? new Color(220, 53, 69, alpha) : new Color(185, 45, 130, alpha));
                gp.fillRect(px, py, 3, 3);
            }
            gp.dispose();
        }

        private void renderFloatingTexts(Graphics2D g2d, GameViewState state) {
            if (state.floatingTexts.isEmpty()) return;

            Font hudFont = MenuView.fontHud != null ? MenuView.fontHud.deriveFont(13f) : new Font("SansSerif", Font.BOLD, 12);
            g2d.setFont(hudFont);

            for (GameViewState.FloatingTextRender ft : state.floatingTexts) {
                if (ft.alpha <= 0.01f) continue;

                int alphaInt = Math.max(0, Math.min(255, (int) (ft.alpha * 255)));
                int shadowAlpha = Math.max(0, Math.min(255, (int) (ft.alpha * 210)));

                int textW = g2d.getFontMetrics().stringWidth(ft.text);
                int tx = (int) ft.x - (textW / 2);
                int ty = (int) ft.y;

                // Bayangan tipis agar tulisan terbaca jelas di atas arena
                g2d.setColor(new Color(15, 8, 10, shadowAlpha));
                g2d.drawString(ft.text, tx + 1, ty + 1);

                // Tulisan utama menggunakan font HUD dengan fading halus
                g2d.setColor(new Color(ft.r, ft.g, ft.b, alphaInt));
                g2d.drawString(ft.text, tx, ty);
            }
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
            g2d.drawString("AGENT: " + state.playerUsername, 20, 24);
            g2d.setColor(COLOR_TEXT);
            g2d.drawString("LEVEL: " + state.currentLevel + "  |  WAVE: " + state.waveNumber + "/" + state.maxWaves, 20, 44);

            String cellStatus = "HEALTHY CELLS: " + (state.aliveCellsCount - state.infectedCellsCount) + " / " + state.totalCellsCount;
            int centerX = width / 2;

            if (state.infectedCellsCount > 0) {
                g2d.setColor(new Color(255, 60, 80));
                cellStatus += "  (INFECTED: " + state.infectedCellsCount + ")";
            } else {
                g2d.setColor(COLOR_SAGE_KUSAM);
            }
            int cellW = g2d.getFontMetrics().stringWidth(cellStatus);
            g2d.drawString(cellStatus, centerX - cellW / 2, 34);

            // Kanan: Score & Ammo Capacity (Fire) / Reload Status
            g2d.setColor(COLOR_TEXT);
            String scoreText = "SCORE: " + state.currentScore;
            String ammoText = state.reloading
                    ? String.format("RELOAD: %.1fs", state.reloadTimer)
                    : "AMMO: " + state.currentAmmo + " / " + state.maxAmmo;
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
            g2d.setColor(new Color(15, 5, 8, 225));
            g2d.fillRect(0, 0, width, height);

            int centerX = width / 2;
            int centerY = height / 2;

            // Judul GAME OVER tepat di tengah
            g2d.setFont(MenuView.fontTitleLarge != null ? MenuView.fontTitleLarge.deriveFont(44f) : new Font("SansSerif", Font.BOLD, 40));
            g2d.setColor(new Color(255, 23, 68));
            String title = "GAME OVER";
            int tW = g2d.getFontMetrics().stringWidth(title);
            g2d.drawString(title, centerX - tW / 2, centerY - 32);

            // Subjudul di bawahnya
            g2d.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(16f) : new Font("SansSerif", Font.BOLD, 15));
            g2d.setColor(COLOR_TEXT);
            String sub = "you can't protect the whole cell!";
            int sW = g2d.getFontMetrics().stringWidth(sub);
            g2d.drawString(sub, centerX - sW / 2, centerY + 6);

            // Dua Tombol: RETRY dan MENU (SPACE)
            int btnW = 175;
            int btnH = 44;
            int gap = 20;
            int btnY = centerY + 34;
            int retryX = centerX - btnW - (gap / 2);
            int menuX = centerX + (gap / 2);

            retryButtonBounds = new Rectangle(retryX, btnY, btnW, btnH);
            menuButtonBounds = new Rectangle(menuX, btnY, btnW, btnH);

            boolean hoverRetry = hoverPoint != null && retryButtonBounds.contains(hoverPoint);
            boolean hoverMenu = hoverPoint != null && menuButtonBounds.contains(hoverPoint);

            drawOverlayButton(g2d, retryButtonBounds, "RETRY", COLOR_SAGE_KUSAM, hoverRetry);
            drawOverlayButton(g2d, menuButtonBounds, "MENU (SPACE)", COLOR_MAROON, hoverMenu);
        }

        private void drawOverlayButton(Graphics2D g2d, Rectangle rect, String label, Color bg, boolean hovered) {
            Color fill = hovered ? bg.brighter() : bg;
            g2d.setColor(fill);
            g2d.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);

            g2d.setColor(hovered ? Color.WHITE : COLOR_KUNING_MENUA);
            g2d.setStroke(new BasicStroke(hovered ? 2.2f : 1.6f));
            g2d.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);

            g2d.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(14f) : new Font("SansSerif", Font.BOLD, 14));
            g2d.setColor(COLOR_TEXT);
            FontMetrics fm = g2d.getFontMetrics();
            int textX = rect.x + (rect.width - fm.stringWidth(label)) / 2;
            int textY = rect.y + (rect.height - fm.getHeight()) / 2 + fm.getAscent();
            g2d.drawString(label, textX, textY);
        }

        private void renderWaveStartingOverlay(Graphics2D g2d, int width, int height, int waveNumber) {
            g2d.setColor(new Color(25, 20, 32, 165));
            g2d.fillRect(0, height / 2 - 50, width, 100);

            g2d.setFont(MenuView.fontTitleLarge != null ? MenuView.fontTitleLarge.deriveFont(30f) : new Font("SansSerif", Font.BOLD, 26));
            g2d.setColor(COLOR_KUNING_MENUA);
            String title = "WAVE " + waveNumber + " - GET READY!";
            int tW = g2d.getFontMetrics().stringWidth(title);
            g2d.drawString(title, width / 2 - tW / 2, height / 2);

            g2d.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(14f) : new Font("SansSerif", Font.BOLD, 13));
            g2d.setColor(COLOR_TEXT);
            String sub = "Enemies are incoming...";
            int sW = g2d.getFontMetrics().stringWidth(sub);
            g2d.drawString(sub, width / 2 - sW / 2, height / 2 + 30);
        }

        private void renderWaveClearedOverlay(Graphics2D g2d, int width, int height, GameViewState state) {
            g2d.setColor(new Color(20, 35, 25, 170));
            g2d.fillRect(0, height / 2 - 50, width, 100);

            boolean isLevelComplete = state.waveNumber >= state.maxWaves;
            g2d.setFont(MenuView.fontTitleLarge != null ? MenuView.fontTitleLarge.deriveFont(32f) : new Font("SansSerif", Font.BOLD, 28));
            g2d.setColor(COLOR_SAGE_KUSAM);
            String title = isLevelComplete ? "Level complete!" : "WAVE CLEARED!";
            int tW = g2d.getFontMetrics().stringWidth(title);
            g2d.drawString(title, width / 2 - tW / 2, height / 2);

            g2d.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(14f) : new Font("SansSerif", Font.BOLD, 13));
            g2d.setColor(COLOR_TEXT);
            String sub = isLevelComplete
                    ? "Click anywhere to continue to the next level..."
                    : "Click anywhere to continue to the next wave...";
            int sW = g2d.getFontMetrics().stringWidth(sub);
            g2d.drawString(sub, width / 2 - sW / 2, height / 2 + 30);
        }
    }
}
