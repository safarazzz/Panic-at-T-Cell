package model;

import java.util.List;

/**
 * MinionFighter
 * Allied Fighter Minion (Killer T-Cell).
 * Autonomous AI with load balancing, target locking, 360-degree patrol sectors, and separation:
 * - Picks the enemy targeted by the fewest other Fighters so minions spread out naturally.
 * - Locks onto its target until defeated instead of switching abruptly.
 * - Patrols its own golden-angle sector around the Lymph Core when idle.
 */
public class MinionFighter extends GameObject {

    private static int nextSlot = 0;

    private double shootCooldown;
    private Bacteria currentTarget;
    private final double guardAngle;
    private final double guardRadius;

    private static final double SHOOT_INTERVAL = 0.75;  // Fires every 0.75 seconds
    private static final double ATTACK_RANGE = 145.0;   // Firing range radius
    private static final double SEPARATION_DIST = 54.0; // Minimum spacing between Fighter minions

    public MinionFighter(double x, double y) {
        super(x, y, 32, 32, 100.0);
        this.shootCooldown = 0;
        int slot = nextSlot++;
        this.guardAngle = slot * 2.399963; // Golden angle (~137.5 deg) for even 360-degree distribution
        this.guardRadius = 135.0 + ((slot % 3) * 35.0);
    }

    public Bacteria getCurrentTarget() {
        return currentTarget;
    }

    /**
     * Fighter AI: Load-balance enemy targets, move into flanking position, and fire antibody projectiles.
     * @return a new Projectile if ready to fire, or null otherwise
     */
    public Projectile updateAI(double deltaSeconds, List<Bacteria> enemies, List<MinionFighter> allFighters, BunkerCore bunker, int firepower) {
        if (shootCooldown > 0) {
            shootCooldown -= deltaSeconds;
        }

        // Lock onto current target while alive; pick a new balanced target otherwise
        if (currentTarget == null || !currentTarget.isAlive()) {
            currentTarget = findBalancedBacteria(enemies, allFighters);
        }

        if (currentTarget != null) {
            double dist = distanceTo(currentTarget);

            if (dist > ATTACK_RANGE) {
                // Approach a personal flanking angle around the target instead of stacking at its center
                double orbitR = ATTACK_RANGE * 0.70;
                double destX = currentTarget.getCenterX() + Math.cos(guardAngle) * orbitR;
                double destY = currentTarget.getCenterY() + Math.sin(guardAngle) * orbitR;
                moveToward(destX, destY, speed * deltaSeconds);
            }

            if (shootCooldown <= 0) {
                shootCooldown = SHOOT_INTERVAL;
                applySeparation(deltaSeconds, allFighters);
                clampBounds();
                return new Projectile(
                    getCenterX(), getCenterY(),
                    currentTarget.getCenterX(), currentTarget.getCenterY(),
                    Projectile.Type.ANTIBODY,
                    firepower
                );
            }
        } else {
            // Idle: Return to assigned 360-degree patrol sector around the Lymph Core
            double guardX = Math.max(55, Math.min(890, bunker.getCenterX() + Math.cos(guardAngle) * guardRadius));
            double guardY = Math.max(90, Math.min(600, bunker.getCenterY() + Math.sin(guardAngle) * guardRadius));
            if (distanceTo(guardX, guardY) > 12.0) {
                moveToward(guardX, guardY, speed * 0.55 * deltaSeconds);
            }
        }

        applySeparation(deltaSeconds, allFighters);
        clampBounds();
        return null;
    }

    private void moveToward(double targetX, double targetY, double step) {
        double dx = targetX - getCenterX();
        double dy = targetY - getCenterY();
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist > 1.0) {
            x += (dx / dist) * step;
            y += (dy / dist) * step;
        }
    }

    /**
     * Load Balancing: Selects the alive enemy with the fewest Fighters targeting it,
     * using nearest distance as a tie-breaker.
     */
    private Bacteria findBalancedBacteria(List<Bacteria> enemies, List<MinionFighter> allFighters) {
        Bacteria best = null;
        int minAssignees = Integer.MAX_VALUE;
        double minDist = Double.MAX_VALUE;

        for (Bacteria b : enemies) {
            if (!b.isAlive()) continue;

            int assignees = 0;
            for (MinionFighter other : allFighters) {
                if (other != this && other.isAlive() && other.getCurrentTarget() == b) {
                    assignees++;
                }
            }

            double dist = distanceTo(b);
            if (assignees < minAssignees || (assignees == minAssignees && dist < minDist)) {
                minAssignees = assignees;
                minDist = dist;
                best = b;
            }
        }

        return best;
    }

    private void applySeparation(double deltaSeconds, List<MinionFighter> allFighters) {
        for (MinionFighter other : allFighters) {
            if (other == this || !other.isAlive()) continue;
            double dx = getCenterX() - other.getCenterX();
            double dy = getCenterY() - other.getCenterY();
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist < SEPARATION_DIST) {
                if (dist < 0.01) {
                    x += Math.cos(guardAngle) * 70.0 * deltaSeconds;
                    y += Math.sin(guardAngle) * 70.0 * deltaSeconds;
                } else {
                    double push = ((SEPARATION_DIST - dist) / SEPARATION_DIST) * 115.0 * deltaSeconds;
                    x += (dx / dist) * push;
                    y += (dy / dist) * push;
                }
            }
        }
    }

    private void clampBounds() {
        x = Math.max(25, Math.min(900, x));
        y = Math.max(65, Math.min(620, y));
    }
}
