package presenter;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SoundManager
 * Singleton audio manager for all BGM (assets/sounds/bgm/) and SFX (assets/sounds/sfx/)
 * using javax.sound.sampled.Clip with in-memory PCM caching so overlapping sound effects
 * play smoothly without disk I/O lag or cutting each other off.
 */
public class SoundManager {

    // Background Music (BGM) paths
    private static final String BGM_MAIN_MENU = "assets/sounds/bgm/main_menu.wav";
    private static final String BGM_IN_GAME   = "assets/sounds/bgm/in_game.wav";

    // Sound Effects (SFX) paths
    private static final String SFX_VICTORY              = "assets/sounds/sfx/victory.wav";
    private static final String SFX_LOSE                 = "assets/sounds/sfx/lose.wav";
    private static final String SFX_PLAYER_WALK          = "assets/sounds/sfx/player_walk.wav";
    private static final String SFX_PLAYER_SHOOT         = "assets/sounds/sfx/player_projectile.WAV";
    private static final String SFX_PLAYER_RELOAD        = "assets/sounds/sfx/player_reload.WAV";
    private static final String SFX_MINION_SHOOT         = "assets/sounds/sfx/minion_projectile.WAV";
    private static final String SFX_MINION_HEAL_CELL     = "assets/sounds/sfx/minion_healing_sel.WAV";
    private static final String SFX_ENEMY_ATTACK_CELL    = "assets/sounds/sfx/enemy_attacking.WAV";
    private static final String SFX_CELL_HEALED          = "assets/sounds/sfx/healed_cell.WAV";
    private static final String SFX_CELL_DEAD            = "assets/sounds/sfx/dying_cell.WAV";
    private static final String SFX_ENEMY_DEAD           = "assets/sounds/sfx/musuh_mati.WAV";
    private static final String SFX_ENEMY_SPAWN          = "assets/sounds/sfx/enemy_spawn.WAV";
    private static final String SFX_SPAWN_MINION_HEALER  = "assets/sounds/sfx/spawn_minion_healing.WAV";
    private static final String SFX_SPAWN_MINION_ATTACK  = "assets/sounds/sfx/spawn_minion_attack.WAV";
    private static final String SFX_POWERUP_ORBS_BATTERY = "assets/sounds/sfx/powerup_orbs_dan_baterai.WAV";
    private static final String SFX_POWERUP_HEALTH_PLUS  = "assets/sounds/sfx/powerup_health_plus.WAV";
    private static final String SFX_USER_CLICK           = "assets/sounds/sfx/user_click.WAV";

    private static class CachedSound {
        final AudioFormat format;
        final byte[] data;

        CachedSound(AudioFormat format, byte[] data) {
            this.format = format;
            this.data = data;
        }
    }

    private static SoundManager instance;

    private int masterVolume = 70; // Default master volume: 70% (0 - 100)
    private int bgmVolume = 60;    // Default BGM volume: 60% (0 - 100)
    private int sfxVolume = 25;    // Default SFX volume: 25% (0 - 100)
    private boolean muted = false;

    private Clip bgmClip;
    private String currentBgmPath;

    private final Map<String, CachedSound> sfxCache = new ConcurrentHashMap<>();
    private final Map<String, Long> lastPlayTime = new ConcurrentHashMap<>();
    private final java.util.List<Clip> activeSfxClips = new java.util.concurrent.CopyOnWriteArrayList<>();

    private SoundManager() {
    }

    public static synchronized SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    // ==========================================
    // BGM CONTROLS
    // ==========================================

    public synchronized void playMainMenuBGM() {
        playBGM(BGM_MAIN_MENU);
    }

    public synchronized void playInGameBGM() {
        playBGM(BGM_IN_GAME);
    }

    public synchronized void stopBGM() {
        if (bgmClip != null) {
            try {
                bgmClip.stop();
                bgmClip.close();
            } catch (Exception ignored) {}
            bgmClip = null;
        }
        currentBgmPath = null;
    }

    public synchronized void stopAll() {
        stopBGM();
    }

    // ==========================================
    // SFX CONTROLS
    // ==========================================

    public void playVictory() {
        stopBGM();
        playSFX(SFX_VICTORY, 0);
    }

    public void playLose() {
        stopBGM();
        playSFX(SFX_LOSE, 0);
    }

    public void playPlayerWalk() {
        playSFX(SFX_PLAYER_WALK, 220);
    }

    public void playPlayerShoot() {
        playSFX(SFX_PLAYER_SHOOT, 60);
    }

    public void playPlayerReload() {
        playSFX(SFX_PLAYER_RELOAD, 200);
    }

    public void playMinionShoot() {
        playSFX(SFX_MINION_SHOOT, 80);
    }

    public void playMinionHealCell() {
        playSFX(SFX_MINION_HEAL_CELL, 150);
    }

    public void playEnemyAttackCell() {
        playSFX(SFX_ENEMY_ATTACK_CELL, 350);
    }

    public void playCellHealed() {
        playSFX(SFX_CELL_HEALED, 100);
    }

    public void playCellDead() {
        playSFX(SFX_CELL_DEAD, 120);
    }

    public void playEnemyDead() {
        playSFX(SFX_ENEMY_DEAD, 60);
    }

    public void playEnemySpawn() {
        playSFX(SFX_ENEMY_SPAWN, 250);
    }

    public void playSpawnMinionHealer() {
        playSFX(SFX_SPAWN_MINION_HEALER, 100);
    }

    public void playSpawnMinionAttacker() {
        playSFX(SFX_SPAWN_MINION_ATTACK, 100);
    }

    public void playPowerUpOrbsOrBattery() {
        playSFX(SFX_POWERUP_ORBS_BATTERY, 80);
    }

    public void playPowerUpHealthPlus() {
        playSFX(SFX_POWERUP_HEALTH_PLUS, 80);
    }

    public void playUserClick() {
        playSFX(SFX_USER_CLICK, 40);
    }

    // ==========================================
    // INTERNAL AUDIO ENGINE
    // ==========================================

    private void playBGM(String path) {
        if (path.equals(currentBgmPath) && bgmClip != null && bgmClip.isRunning()) {
            return;
        }

        stopBGM();

        Clip clip = loadStreamClip(path);
        if (clip != null) {
            bgmClip = clip;
            currentBgmPath = path;
            applyVolume(bgmClip, getEffectiveBgmLevel());
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgmClip.start();
        }
    }

    private void playSFX(String path, long minIntervalMs) {
        if (muted || masterVolume <= 0 || sfxVolume <= 0) return;

        long now = System.currentTimeMillis();
        if (minIntervalMs > 0) {
            Long last = lastPlayTime.get(path);
            if (last != null && (now - last) < minIntervalMs) {
                return;
            }
        }
        lastPlayTime.put(path, now);

        CachedSound cached = sfxCache.computeIfAbsent(path, this::loadCachedSound);
        if (cached == null) return;

        try {
            Clip clip = AudioSystem.getClip();
            AudioInputStream ais = new AudioInputStream(
                new ByteArrayInputStream(cached.data),
                cached.format,
                cached.data.length / cached.format.getFrameSize()
            );
            clip.open(ais);
            applyVolume(clip, getEffectiveSfxLevel());
            activeSfxClips.add(clip);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    activeSfxClips.remove(clip);
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception e) {
            System.err.println("[AUDIO] Failed to play SFX '" + path + "': " + e.getMessage());
        }
    }

    private CachedSound loadCachedSound(String path) {
        try {
            File file = resolveAudioFile(path);
            if (file == null) {
                System.err.println("[AUDIO] SFX file not found: " + path);
                return null;
            }

            try (AudioInputStream raw = AudioSystem.getAudioInputStream(file)) {
                AudioInputStream pcmStream = to16BitPCM(raw);
                AudioFormat format = pcmStream.getFormat();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int read;
                while ((read = pcmStream.read(buffer)) != -1) {
                    baos.write(buffer, 0, read);
                }
                return new CachedSound(format, baos.toByteArray());
            }
        } catch (Exception e) {
            System.err.println("[AUDIO] Failed to load SFX '" + path + "': " + e.getMessage());
            return null;
        }
    }

    private Clip loadStreamClip(String path) {
        try {
            File file = resolveAudioFile(path);
            if (file == null) {
                System.err.println("[AUDIO] BGM file not found: " + path);
                return null;
            }

            AudioInputStream raw = AudioSystem.getAudioInputStream(file);
            AudioInputStream pcmStream = to16BitPCM(raw);
            Clip clip = AudioSystem.getClip();
            clip.open(pcmStream);
            return clip;
        } catch (Exception e) {
            System.err.println("[AUDIO] Failed to load BGM '" + path + "': " + e.getMessage());
            return null;
        }
    }

    private File resolveAudioFile(String path) {
        File file = new File(path);
        if (file.exists()) return file;
        // Fallback if the file extension casing differs (.wav vs .WAV)
        String alt = path.endsWith(".WAV")
                ? path.substring(0, path.length() - 4) + ".wav"
                : path.substring(0, path.length() - 4) + ".WAV";
        File altFile = new File(alt);
        return altFile.exists() ? altFile : null;
    }

    private AudioInputStream to16BitPCM(AudioInputStream ais) {
        AudioFormat base = ais.getFormat();
        if (base.getEncoding() == AudioFormat.Encoding.PCM_SIGNED && base.getSampleSizeInBits() == 16) {
            return ais;
        }
        AudioFormat decoded = new AudioFormat(
            AudioFormat.Encoding.PCM_SIGNED,
            base.getSampleRate(),
            16,
            base.getChannels(),
            base.getChannels() * 2,
            base.getSampleRate(),
            false
        );
        return AudioSystem.getAudioInputStream(decoded, ais);
    }

    private double getEffectiveBgmLevel() {
        if (muted) return 0.0;
        return (masterVolume / 100.0) * (bgmVolume / 100.0);
    }

    private double getEffectiveSfxLevel() {
        if (muted) return 0.0;
        return (masterVolume / 100.0) * (sfxVolume / 100.0);
    }

    private void applyVolume(Clip clip, double level) {
        if (clip == null) return;
        try {
            if (clip.isControlSupported(BooleanControl.Type.MUTE)) {
                BooleanControl muteCtrl = (BooleanControl) clip.getControl(BooleanControl.Type.MUTE);
                muteCtrl.setValue(muted || level <= 0.0);
            }
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                if (muted || level <= 0.0) {
                    gainControl.setValue(gainControl.getMinimum());
                } else {
                    float dB = (float) (Math.log10(level) * 20.0);
                    dB = Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB));
                    gainControl.setValue(dB);
                }
            }
        } catch (Exception ignored) {}
    }

    private void refreshAllActiveVolumes() {
        applyVolume(bgmClip, getEffectiveBgmLevel());
        double sfxLevel = getEffectiveSfxLevel();
        for (Clip c : activeSfxClips) {
            applyVolume(c, sfxLevel);
        }
    }

    public int getMasterVolume() {
        return masterVolume;
    }

    public synchronized void setMasterVolume(int masterVolume) {
        this.masterVolume = Math.max(0, Math.min(100, masterVolume));
        refreshAllActiveVolumes();
    }

    public int getBgmVolume() {
        return bgmVolume;
    }

    public synchronized void setBgmVolume(int bgmVolume) {
        this.bgmVolume = Math.max(0, Math.min(100, bgmVolume));
        applyVolume(bgmClip, getEffectiveBgmLevel());
    }

    public int getSfxVolume() {
        return sfxVolume;
    }

    public synchronized void setSfxVolume(int sfxVolume) {
        this.sfxVolume = Math.max(0, Math.min(100, sfxVolume));
        double sfxLevel = getEffectiveSfxLevel();
        for (Clip c : activeSfxClips) {
            applyVolume(c, sfxLevel);
        }
    }

    public int getVolume() {
        return masterVolume;
    }

    public synchronized void setVolume(int volume) {
        setMasterVolume(volume);
    }

    public boolean isMuted() {
        return muted;
    }

    public synchronized void setMuted(boolean muted) {
        this.muted = muted;
        refreshAllActiveVolumes();
    }
}
