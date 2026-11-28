package model;

import java.util.List;

/**
 * Bacteria
 * Musuh Kuman / Virus Patogen.
 * AI Cerdas:
 * 1. Prioritas utama: Mencari sel sehat yang rentan (tidak sedang kebal imunitas).
 * 2. Begitu sampai, menginfeksi sel tersebut.
 * 3. Jika sel sudah terinfeksi, mencari sel sehat lain untuk menyebarkan wabah ke area lain.
 * 4. Jika seluruh sel sudah terinfeksi, membantu mempercepat penghancuran sel (applyToxin).
 * Kekuatan & kecepatan telah ditingkatkan agar menjadi ancaman nyata dan tidak stuck.
 */
public class Bacteria extends GameObject {

    private int hp;
    private int maxHp;
    private OrganCell currentTarget;
    private double lingerTimer;

    public Bacteria(double x, double y, int level) {
        // Pace jalan lebih tenang & HP seimbang agar pertempuran tidak terasa terlalu sibuk
        super(x, y, 34, 34, 64.0 + (level * 5.0));
        this.maxHp = 22 + (level * 8);
        this.hp = maxHp;
        this.lingerTimer = 0;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void takeDamage(int damage) {
        this.hp -= damage;
        if (this.hp <= 0) {
            this.hp = 0;
            this.alive = false;
        }
    }

    /**
     * AI Kuman: Cari target sel secara dinamis
     * @return true jika kuman sedang menginfeksi/menyerang sel pada frame ini
     */
    public boolean updateAI(double deltaSeconds, List<OrganCell> cells) {
        if (lingerTimer > 0) {
            lingerTimer -= deltaSeconds;
        }

        // Tetap menempel & menggerogoti target saat ini selama masa linger belum habis
        if (currentTarget == null || !currentTarget.isAlive() || currentTarget.isDead()
                || (currentTarget.isHealthy() && !currentTarget.canBeInfected())
                || (lingerTimer <= 0 && currentTarget.isInfected())) {
            currentTarget = findTargetCell(cells);
        }

        OrganCell target = currentTarget;

        if (target != null) {
            double dist = distanceTo(target);

            if (dist > 20.0) {
                double dx = target.getCenterX() - getCenterX();
                double dy = target.getCenterY() - getCenterY();
                x += (dx / dist) * speed * deltaSeconds;
                y += (dy / dist) * speed * deltaSeconds;
            } else {
                // Di dekat sel target:
                if (target.canBeInfected()) {
                    target.infect();
                    lingerTimer = 7.0; // Fokus menggerogoti sel ini selama 7 detik sebelum pindah
                    return true;
                } else if (target.isInfected()) {
                    target.applyToxin(deltaSeconds);
                    return true;
                }
            }
        } else {
            // Jika tidak ada target aktif, gerak patroli perlahan
            x += (Math.cos(System.currentTimeMillis() * 0.002)) * (speed * 0.5) * deltaSeconds;
            y += (Math.sin(System.currentTimeMillis() * 0.002)) * (speed * 0.5) * deltaSeconds;
        }
        return false;
    }

    /**
     * Memilih sel target dengan memprioritaskan sel sehat yang rentan (bukan yang kebal).
     * Jika semua sel sehat sedang kebal / habis, beralih ke sel terinfeksi terdekat untuk mempercepat kematian.
     */
    private OrganCell findTargetCell(List<OrganCell> cells) {
        // Prioritas 1: Sel sehat yang bisa diinfeksi (tidak kebal)
        OrganCell nearestHealthy = null;
        double minHealthyDist = Double.MAX_VALUE;

        for (OrganCell c : cells) {
            if (c.isAlive() && c.canBeInfected()) {
                double dist = distanceTo(c);
                if (dist < minHealthyDist) {
                    minHealthyDist = dist;
                    nearestHealthy = c;
                }
            }
        }

        if (nearestHealthy != null) {
            return nearestHealthy;
        }

        // Prioritas 2: Sel terinfeksi untuk diracuni lebih dalam
        OrganCell nearestInfected = null;
        double minInfectedDist = Double.MAX_VALUE;

        for (OrganCell c : cells) {
            if (c.isAlive() && c.isInfected()) {
                double dist = distanceTo(c);
                if (dist < minInfectedDist) {
                    minInfectedDist = dist;
                    nearestInfected = c;
                }
            }
        }

        return nearestInfected;
    }
}
