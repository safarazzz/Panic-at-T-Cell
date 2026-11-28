package model;

/**
 * Projectile
 * Objek peluru atau semprotan yang melesat di udara:
 * 1. ANTIBODY : Ditembakkan Minion Penyerang untuk melukai kuman virus.
 * 2. HEAL_ANTIDOTE : Disemprotkan Player Hero / Minion Pemadam untuk meredakan radang pada sel tubuh.
 */
public class Projectile extends GameObject {

    public enum Type {
        ANTIBODY,
        HEAL_ANTIDOTE
    }

    private Type type;
    private double vx;
    private double vy;
    private int power; // Nilai damage atau penyembuhan
    private double lifeTimer;

    public Projectile(double startX, double startY, double targetX, double targetY, Type type, int power) {
        super(startX - 5, startY - 5, 12, 12, 340.0);
        this.type = type;
        this.power = power;
        this.lifeTimer = 1.8; // Masa hidup peluru maksimal 1.8 detik

        double dx = targetX - startX;
        double dy = targetY - startY;
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist == 0) {
            this.vx = speed;
            this.vy = 0;
        } else {
            this.vx = (dx / dist) * speed;
            this.vy = (dy / dist) * speed;
        }
    }

    public Type getType() {
        return type;
    }

    public int getPower() {
        return power;
    }

    public void update(double deltaSeconds) {
        x += vx * deltaSeconds;
        y += vy * deltaSeconds;

        lifeTimer -= deltaSeconds;
        if (lifeTimer <= 0) {
            alive = false;
        }

        // Hilang jika keluar batas layar
        if (x < 10 || x > 950 || y < 60 || y > 670) {
            alive = false;
        }
    }
}

