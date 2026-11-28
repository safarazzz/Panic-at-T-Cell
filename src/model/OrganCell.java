package model;

/**
 * OrganCell
 * Objek sel organ tubuh yang harus dilindungi.
 * Memiliki 3 status: HEALTHY (sehat), INFECTED (terinfeksi racun), DEAD (mati/nekrosis).
 * Mendukung 4 tahapan visual peradangan (Normal, Infeksi, Parah, Sekarat) dan 5 frame animasi kematian.
 * Dilengkapi timer imunitas pasca sembuh untuk mencegah infinite stuck loop dengan virus.
 */
public class OrganCell extends GameObject {

    public enum State {
        HEALTHY,
        INFECTED,
        DEAD
    }

    private State state;
    private double burnTimer;
    public static final double MAX_BURN_TIME = 16.0;
    private double immunityTimer;
    private double deathTimer;
    private double attackFlashTimer;
    private double healFlashTimer;

    public OrganCell(double x, double y) {
        super(x, y, 44, 44, 0); // Ukuran proporsional 44x44
        this.state = State.HEALTHY;
        this.burnTimer = MAX_BURN_TIME;
        this.immunityTimer = 0;
        this.deathTimer = 0;
        this.attackFlashTimer = 0;
        this.healFlashTimer = 0;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
        if (state == State.DEAD) {
            this.burnTimer = 0;
            this.deathTimer = 0;
        }
    }

    public boolean isHealthy() {
        return state == State.HEALTHY;
    }

    public boolean isInfected() {
        return state == State.INFECTED;
    }

    public boolean isDead() {
        return state == State.DEAD;
    }

    public boolean isImmune() {
        return immunityTimer > 0;
    }

    public boolean canBeInfected() {
        return state == State.HEALTHY && immunityTimer <= 0;
    }

    public double getBurnTimer() {
        return burnTimer;
    }

    public double getInfectionProgress() {
        return Math.max(0, Math.min(1.0, burnTimer / MAX_BURN_TIME));
    }

    public double getDeathTimer() {
        return deathTimer;
    }

    public boolean isBeingAttacked() {
        return attackFlashTimer > 0;
    }

    public boolean isBeingHealed() {
        return healFlashTimer > 0;
    }

    /**
     * Mengembalikan indeks frame kematian 0..4 (5 frame animasi kematian).
     * Setiap frame dimainkan selama 0.12 detik, dan frame terakhir (4) menetap di layar.
     */
    public int getDeathFrameIndex() {
        int idx = (int) (deathTimer / 0.12);
        return Math.min(4, Math.max(0, idx));
    }

    /**
     * Kuman menginfeksi sel (hanya jika sedang sehat dan tidak dalam masa kebal imunitas).
     * Dimulai pada 70% ketahanan (11.2 dari 16.0) agar sel tidak bisa sembuh instan dalam 1 semprotan.
     */
    public void infect() {
        if (canBeInfected()) {
            state = State.INFECTED;
            burnTimer = MAX_BURN_TIME * 0.70;
            attackFlashTimer = 0.65;
        }
    }

    /**
     * Kuman yang menempel aktif menyuntikkan racun peradangan tambahan secara bertahap (tidak instan)
     */
    public void applyToxin(double deltaSeconds) {
        if (state == State.INFECTED) {
            attackFlashTimer = 0.45; // Aura diserang terus berkedip selama kuman menempel
            burnTimer -= deltaSeconds * 0.35; // Tambahan racun moderat
            if (burnTimer <= 0) {
                burnTimer = 0;
                state = State.DEAD;
                deathTimer = 0;
            }
        }
    }

    /**
     * Menyembuhkan sel secara instan (dipakai saat mengambil Power-Up Heal All Cells atau reset wave)
     * @return true jika sebelumnya sel sedang terinfeksi
     */
    public boolean cureInstantly() {
        if (state == State.INFECTED) {
            state = State.HEALTHY;
            burnTimer = MAX_BURN_TIME;
            immunityTimer = 2.2;
            healFlashTimer = 0.75;
            return true;
        }
        return false;
    }

    /**
     * Player atau Minion Pemadam menyembuhkan sel dari racun secara bertahap.
     * Saat sembuh total, sel mendapatkan jeda imunitas 2.2 detik agar kuman tidak langsung menginfeksinya ulang.
     * @param amount jumlah penyembuhan
     * @return true jika sel berhasil sembuh total
     */
    public boolean heal(double amount) {
        if (state != State.INFECTED) return false;

        healFlashTimer = 0.65; // Aura sembuh berkedip
        burnTimer += (amount / 25.0);
        if (burnTimer >= MAX_BURN_TIME) {
            state = State.HEALTHY;
            burnTimer = MAX_BURN_TIME;
            immunityTimer = 2.2; // Masa kebal pasca sembuh (mencegah loop stuck)
            return true;
        }
        return false;
    }

    public void update(double deltaSeconds) {
        if (attackFlashTimer > 0) {
            attackFlashTimer -= deltaSeconds;
            if (attackFlashTimer < 0) attackFlashTimer = 0;
        }
        if (healFlashTimer > 0) {
            healFlashTimer -= deltaSeconds;
            if (healFlashTimer < 0) healFlashTimer = 0;
        }
        if (immunityTimer > 0) {
            immunityTimer -= deltaSeconds;
            if (immunityTimer < 0) immunityTimer = 0;
        }

        if (state == State.INFECTED) {
            burnTimer -= deltaSeconds * 0.80; // Pengurangan alami lebih lambat (~14 detik jika dibiarkan)
            if (burnTimer <= 0) {
                burnTimer = 0;
                state = State.DEAD;
                deathTimer = 0;
            }
        } else if (state == State.DEAD) {
            deathTimer += deltaSeconds;
        }
    }
}
