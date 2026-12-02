package model;

/**
 * OrganCell
 * Stationary organ cell that the player and minions must protect.
 * Has 3 states: HEALTHY, INFECTED, and DEAD (necrosis).
 * Supports 4 visual damage stages, a 5-frame death animation, post-heal immunity
 * (to prevent instant re-infection loops), and visual flash timers for attack/heal feedback.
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
        super(x, y, 44, 44, 0);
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
     * Returns the current death animation frame index (0..4 for 5 frames).
     * Each frame lasts 0.12 seconds, and the final frame (4) remains visible.
     */
    public int getDeathFrameIndex() {
        int idx = (int) (deathTimer / 0.12);
        return Math.min(4, Math.max(0, idx));
    }

    /**
     * Infects this cell if it is healthy and not currently in post-heal immunity.
     * Starts at 70% remaining health (11.2 / 16.0) so healing requires sustained effort rather than 1 hit.
     */
    public void infect() {
        if (canBeInfected()) {
            state = State.INFECTED;
            burnTimer = MAX_BURN_TIME * 0.70;
            attackFlashTimer = 0.65;
        }
    }

    public void applyToxin(double deltaSeconds) {
        applyToxin(deltaSeconds, 1.0);
    }

    /**
     * Applies continuous toxin damage while an enemy stays latched onto this infected cell.
     */
    public void applyToxin(double deltaSeconds, double multiplier) {
        if (state == State.INFECTED) {
            attackFlashTimer = 0.45; // Keep attack aura pulsing while enemy is attached
            burnTimer -= deltaSeconds * 0.55 * multiplier;
            if (burnTimer <= 0) {
                burnTimer = 0;
                state = State.DEAD;
                deathTimer = 0;
            }
        }
    }

    /**
     * Instantly cures the cell (used by the HEAL_ALL_CELLS power-up).
     * @return true if the cell was previously infected
     */
    public boolean cureInstantly() {
        if (state == State.INFECTED) {
            state = State.HEALTHY;
            burnTimer = MAX_BURN_TIME;
            immunityTimer = 1.2;
            healFlashTimer = 0.75;
            return true;
        }
        return false;
    }

    /**
     * Gradually heals an infected cell from toxin damage.
     * Once fully healed, grants a brief 1.2-second immunity window to prevent immediate re-infection loops.
     * @param amount healing power applied
     * @return true if the cell becomes completely healthy
     */
    public boolean heal(double amount) {
        if (state != State.INFECTED) return false;

        healFlashTimer = 0.65;
        burnTimer += (amount / 25.0);
        if (burnTimer >= MAX_BURN_TIME) {
            state = State.HEALTHY;
            burnTimer = MAX_BURN_TIME;
            immunityTimer = 1.2;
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
            burnTimer -= deltaSeconds * 0.75; // Natural toxin decay (-0.75/sec)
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
