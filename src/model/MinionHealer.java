package model;

import java.util.List;

/**
 * MinionHealer
 * Minion Kawan Tipe Pemadam (Helper T-Cell).
 * AI Otomatis: Mencari sel organ terdekat yang sedang terinfeksi racun (isInfected),
 * bergerak mendekatinya, dan menyemprotkan cairan penawar hingga sembuh.
 */
public class MinionHealer extends GameObject {

    private double healCooldown;
    private static final double HEAL_INTERVAL = 0.65; // Semprot bertahap tiap 0.65 detik
    private static final double HEAL_RANGE = 45.0; // Jarak semprot

    public MinionHealer(double x, double y) {
        super(x, y, 32, 32, 105.0); // Kecepatan minion pemadam lebih tenang
        this.healCooldown = 0;
    }

    /**
     * AI Pemadam: Cari sel terinfeksi terdekat dan gerak ke sana
     * @return 0 = tidak menyemprot, 1 = menyemprot, 2 = menyemprot & sel sembuh total
     */
    public int updateAI(double deltaSeconds, List<OrganCell> cells, BunkerCore bunker) {
        if (healCooldown > 0) {
            healCooldown -= deltaSeconds;
        }

        OrganCell target = findNearestInfectedCell(cells);

        if (target != null) {
            double dist = distanceTo(target);
            if (dist > HEAL_RANGE) {
                // Bergerak mendekati sel
                double dx = target.getCenterX() - getCenterX();
                double dy = target.getCenterY() - getCenterY();
                x += (dx / dist) * speed * deltaSeconds;
                y += (dy / dist) * speed * deltaSeconds;
            } else {
                // Dalam radius semprot: sembuhkan sel
                if (healCooldown <= 0) {
                    boolean cured = target.heal(45.0); // +1.8s per semprotan, butuh ~3-6 detik untuk sembuh total
                    healCooldown = HEAL_INTERVAL;
                    return cured ? 2 : 1;
                }
            }
        } else {
            // Idle: Berpatroli pelan di sekitar bunker
            double distToBunker = distanceTo(bunker);
            if (distToBunker > 110) {
                double dx = bunker.getCenterX() - getCenterX();
                double dy = bunker.getCenterY() - getCenterY();
                x += (dx / distToBunker) * (speed * 0.5) * deltaSeconds;
                y += (dy / distToBunker) * (speed * 0.5) * deltaSeconds;
            }
        }
        return 0;
    }

    private OrganCell findNearestInfectedCell(List<OrganCell> cells) {
        OrganCell nearest = null;
        double minDist = Double.MAX_VALUE;

        for (OrganCell c : cells) {
            if (c.isAlive() && c.isInfected()) {
                double dist = distanceTo(c);
                if (dist < minDist) {
                    minDist = dist;
                    nearest = c;
                }
            }
        }
        return nearest;
    }
}

