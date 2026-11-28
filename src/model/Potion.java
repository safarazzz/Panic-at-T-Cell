package model;

/**
 * Potion
 * Kapsul ramuan yang jatuh saat kuman dimusnahkan:
 * 1. PERMANENT_FIRE : Menambah kapasitas peluru (fire) secara permanen (tersimpan ke database).
 * 2. TEMPORARY_WAVE_DAMAGE : Memberikan buff pengganda damage penyerang.
 * 3. HEAL_ALL_CELLS : Menyembuhkan seluruh sel organ yang sedang terinfeksi pada wave saat itu juga.
 */
public class Potion extends GameObject {

    public enum Type {
        PERMANENT_FIRE,
        TEMPORARY_WAVE_DAMAGE,
        HEAL_ALL_CELLS
    }

    private final Type type;
    private double durationTimer;

    public Potion(double x, double y, Type type) {
        super(x, y, 24, 24, 0);
        this.type = type;
        this.durationTimer = 20.0; // Potion bertahan 20 detik di arena
    }

    public Type getType() {
        return type;
    }

    public void update(double deltaSeconds) {
        durationTimer -= deltaSeconds;
        if (durationTimer <= 0) {
            alive = false;
        }
    }
}
