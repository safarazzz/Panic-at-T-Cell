package model;

import java.util.List;

/**
 * Bacteria
 * Pathogen enemy with 3 distinct variants:
 * - NORMAL : Balanced size, speed, and HP.
 * - SWIFT  : Small size, fast movement, low HP.
 * - TANK   : Large size, slow movement, high HP, and stronger toxin decay.
 */
public class Bacteria extends GameObject {

    public enum Type {
        NORMAL,
        SWIFT,
        TANK
    }

    private final Type type;
    private int hp;
    private final int maxHp;
    private final double toxinMultiplier;
    private OrganCell currentTarget;
    private double lingerTimer;
    private double hitFlashTimer;
    private boolean attacking;

    public Bacteria(double x, double y, int level) {
        this(x, y, level, Type.NORMAL);
    }

    public Bacteria(double x, double y, int level, Type type) {
        super(x, y, getWidthForType(type), getWidthForType(type), getSpeedForType(level, type));
        this.type = type;

        if (type == Type.SWIFT) {
            this.maxHp = 14 + (level * 5);
            this.toxinMultiplier = 0.85;
        } else if (type == Type.TANK) {
            this.maxHp = 55 + (level * 18);
            this.toxinMultiplier = 1.45;
        } else {
            this.maxHp = 22 + (level * 8);
            this.toxinMultiplier = 1.0;
        }

        this.hp = this.maxHp;
        this.lingerTimer = 0;
        this.hitFlashTimer = 0;
        this.attacking = false;
    }

    private static int getWidthForType(Type type) {
        if (type == Type.SWIFT) return 28;
        if (type == Type.TANK) return 44;
        return 34;
    }

    private static double getSpeedForType(int level, Type type) {
        if (type == Type.SWIFT) return 96.0 + (level * 6.0);
        if (type == Type.TANK) return 42.0 + (level * 3.0);
        return 64.0 + (level * 5.0);
    }

    public Type getType() {
        return type;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public boolean isHitFlashing() {
        return hitFlashTimer > 0;
    }

    public boolean isAttacking() {
        return attacking;
    }

    public void takeDamage(int damage) {
        this.hp -= damage;
        this.hitFlashTimer = 0.12;
        if (this.hp <= 0) {
            this.hp = 0;
            this.alive = false;
        }
    }

    /**
     * Enemy AI: Moves toward a vulnerable healthy cell, infects it, and lingers to apply toxin
     * before seeking the next target.
     * @return true if the enemy is actively infecting or applying toxin to a cell this frame
     */
    public boolean updateAI(double deltaSeconds, List<OrganCell> cells) {
        if (hitFlashTimer > 0) {
            hitFlashTimer -= deltaSeconds;
            if (hitFlashTimer < 0) hitFlashTimer = 0;
        }
        if (lingerTimer > 0) {
            lingerTimer -= deltaSeconds;
        }

        if (currentTarget == null || !currentTarget.isAlive() || currentTarget.isDead()
                || (currentTarget.isHealthy() && !currentTarget.canBeInfected())
                || (lingerTimer <= 0 && currentTarget.isInfected())) {
            currentTarget = findTargetCell(cells);
        }

        OrganCell target = currentTarget;

        if (target != null) {
            double dist = distanceTo(target);

            if (dist > 20.0) {
                attacking = false;
                double dx = target.getCenterX() - getCenterX();
                double dy = target.getCenterY() - getCenterY();
                x += (dx / dist) * speed * deltaSeconds;
                y += (dy / dist) * speed * deltaSeconds;
            } else {
                attacking = true;
                if (target.canBeInfected()) {
                    target.infect();
                    lingerTimer = 7.0;
                    return true;
                } else if (target.isInfected()) {
                    target.applyToxin(deltaSeconds, toxinMultiplier);
                    return true;
                }
            }
        } else {
            attacking = false;
            // Gentle idle patrol if no valid cell targets remain
            x += (Math.cos(System.currentTimeMillis() * 0.002)) * (speed * 0.5) * deltaSeconds;
            y += (Math.sin(System.currentTimeMillis() * 0.002)) * (speed * 0.5) * deltaSeconds;
        }
        return false;
    }

    private OrganCell findTargetCell(List<OrganCell> cells) {
        // Priority 1: Nearest healthy cell that is not currently immune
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

        // Priority 2: Nearest infected cell to accelerate toxin damage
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
