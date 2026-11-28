package model;

import java.util.List;

/**
 * MinionFighter
 * Minion Kawan Tipe Penyerang (Killer T-Cell).
 * AI Otomatis: Mencari virus/kuman patogen terdekat, bergerak mendekat ke jarak tembak,
 * lalu menembakkan peluru antibodi perusak secara berkala.
 */
public class MinionFighter extends GameObject {

    private double shootCooldown;
    private static final double SHOOT_INTERVAL = 0.75; // Menembak tiap 0.75 detik
    private static final double ATTACK_RANGE = 145.0; // Radius tembak

    public MinionFighter(double x, double y) {
        super(x, y, 32, 32, 100.0); // Kecepatan minion penyerang lebih tenang
        this.shootCooldown = 0;
    }

    /**
     * AI Penyerang: Cari kuman terdekat dan tembak peluru antibodi
     * @return Proyekil baru jika siap menembak, null jika belum
     */
    public Projectile updateAI(double deltaSeconds, List<Bacteria> enemies, BunkerCore bunker, int firepower) {
        if (shootCooldown > 0) {
            shootCooldown -= deltaSeconds;
        }

        Bacteria target = findNearestBacteria(enemies);

        if (target != null) {
            double dist = distanceTo(target);

            // Jika masih jauh, dekati kuman
            if (dist > ATTACK_RANGE) {
                double dx = target.getCenterX() - getCenterX();
                double dy = target.getCenterY() - getCenterY();
                x += (dx / dist) * speed * deltaSeconds;
                y += (dy / dist) * speed * deltaSeconds;
            }

            // Jika dalam jarak tembak, tembak peluru antibodi
            if (shootCooldown <= 0) {
                shootCooldown = SHOOT_INTERVAL;
                return new Projectile(
                    getCenterX(), getCenterY(),
                    target.getCenterX(), target.getCenterY(),
                    Projectile.Type.ANTIBODY,
                    firepower
                );
            }
        } else {
            // Idle: Berjaga di luar bunker
            double distToBunker = distanceTo(bunker);
            if (distToBunker > 140) {
                double dx = bunker.getCenterX() - getCenterX();
                double dy = bunker.getCenterY() - getCenterY();
                x += (dx / distToBunker) * (speed * 0.4) * deltaSeconds;
                y += (dy / distToBunker) * (speed * 0.4) * deltaSeconds;
            }
        }
        return null;
    }

    private Bacteria findNearestBacteria(List<Bacteria> enemies) {
        Bacteria nearest = null;
        double minDist = Double.MAX_VALUE;

        for (Bacteria b : enemies) {
            if (b.isAlive()) {
                double dist = distanceTo(b);
                if (dist < minDist) {
                    minDist = dist;
                    nearest = b;
                }
            }
        }
        return nearest;
    }
}

