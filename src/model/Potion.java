package model;

/**
 * Potion
 * Collectible power-up capsule dropped when an enemy is defeated:
 * 1. PERMANENT_FIRE        : Permanently increases ammo capacity & fighter damage (saved to DB).
 * 2. TEMPORARY_WAVE_DAMAGE : Grants temporary +4 ammo & damage for the current wave only (not saved to DB).
 * 3. HEAL_ALL_CELLS        : Instantly heals all currently infected cells in the wave.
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
        this.durationTimer = 20.0; // Remains on the arena floor for 20 seconds before expiring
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
