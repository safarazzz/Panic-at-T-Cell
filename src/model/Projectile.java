package model;

/**
 * Projectile
 * Moving projectile fired in the arena:
 * 1. ANTIBODY      : Fired by Fighter minions to damage pathogens.
 * 2. HEAL_ANTIDOTE : Fired by the Player Commander to damage pathogens and heal infected cells.
 */
public class Projectile extends GameObject {

    public enum Type {
        ANTIBODY,
        HEAL_ANTIDOTE
    }

    private Type type;
    private double vx;
    private double vy;
    private int power; // Damage or healing strength
    private double lifeTimer;

    public Projectile(double startX, double startY, double targetX, double targetY, Type type, int power) {
        super(startX - 5, startY - 5, 12, 12, 340.0);
        this.type = type;
        this.power = power;
        this.lifeTimer = 1.8; // Maximum projectile lifetime in seconds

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

        // Deactivate if projectile leaves the arena bounds
        if (x < 10 || x > 950 || y < 60 || y > 670) {
            alive = false;
        }
    }
}
