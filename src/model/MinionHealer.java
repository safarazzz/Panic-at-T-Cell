package model;

import java.util.List;

/**
 * MinionHealer
 * Allied Healer Minion (Helper T-Cell).
 * Autonomous AI with load balancing, target locking, 360-degree patrol sectors, and separation:
 * - Picks the infected cell handled by the fewest other Healers so minions spread out naturally.
 * - Locks onto its target until healed or dead.
 * - Patrols its own golden-angle sector around the Lymph Core when idle.
 */
public class MinionHealer extends GameObject {

    private static int nextSlot = 0;

    private double healCooldown;
    private OrganCell currentTarget;
    private final double guardAngle;
    private final double guardRadius;

    private static final double HEAL_INTERVAL = 0.80;   // Sprays every 0.80 seconds (+1.50/sec)
    private static final double HEAL_RANGE = 45.0;      // Healing spray range
    private static final double SEPARATION_DIST = 54.0; // Minimum spacing between Healer minions

    public MinionHealer(double x, double y) {
        super(x, y, 32, 32, 105.0);
        this.healCooldown = 0;
        int slot = nextSlot++;
        this.guardAngle = slot * 2.399963 + 1.1; // Golden angle with offset so Healers don't overlap Fighters
        this.guardRadius = 115.0 + ((slot % 3) * 35.0);
    }

    public OrganCell getCurrentTarget() {
        return currentTarget;
    }

    /**
     * Healer AI: Load-balance infected cells, move into flanking range, and spray antidote.
     * @return 0 = did not spray, 1 = sprayed (still healing), 2 = sprayed and fully cured the cell
     */
    public int updateAI(double deltaSeconds, List<OrganCell> cells, List<MinionHealer> allHealers, BunkerCore bunker) {
        if (healCooldown > 0) {
            healCooldown -= deltaSeconds;
        }

        // Lock onto current target while alive and infected
        if (currentTarget == null || !currentTarget.isAlive() || !currentTarget.isInfected()) {
            currentTarget = findBalancedInfectedCell(cells, allHealers);
        }

        int result = 0;

        if (currentTarget != null) {
            double dist = distanceTo(currentTarget);
            if (dist > HEAL_RANGE) {
                double orbitR = HEAL_RANGE * 0.60;
                double destX = currentTarget.getCenterX() + Math.cos(guardAngle) * orbitR;
                double destY = currentTarget.getCenterY() + Math.sin(guardAngle) * orbitR;
                moveToward(destX, destY, speed * deltaSeconds);
            } else {
                if (healCooldown <= 0) {
                    boolean cured = currentTarget.heal(30.0); // +1.20 per 0.80s = +1.50/sec (outpaced by 2+ enemies)
                    healCooldown = HEAL_INTERVAL;
                    result = cured ? 2 : 1;
                }
            }
        } else {
            // Idle: Return to assigned 360-degree patrol sector around the Lymph Core
            double guardX = Math.max(55, Math.min(890, bunker.getCenterX() + Math.cos(guardAngle) * guardRadius));
            double guardY = Math.max(90, Math.min(600, bunker.getCenterY() + Math.sin(guardAngle) * guardRadius));
            if (distanceTo(guardX, guardY) > 12.0) {
                moveToward(guardX, guardY, speed * 0.55 * deltaSeconds);
            }
        }

        applySeparation(deltaSeconds, allHealers);
        clampBounds();
        return result;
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
     * Load Balancing: Selects the infected cell with the fewest Healers assigned to it,
     * using nearest distance as a tie-breaker.
     */
    private OrganCell findBalancedInfectedCell(List<OrganCell> cells, List<MinionHealer> allHealers) {
        OrganCell best = null;
        int minAssignees = Integer.MAX_VALUE;
        double minDist = Double.MAX_VALUE;

        for (OrganCell c : cells) {
            if (!c.isAlive() || !c.isInfected()) continue;

            int assignees = 0;
            for (MinionHealer other : allHealers) {
                if (other != this && other.isAlive() && other.getCurrentTarget() == c) {
                    assignees++;
                }
            }

            double dist = distanceTo(c);
            if (assignees < minAssignees || (assignees == minAssignees && dist < minDist)) {
                minAssignees = assignees;
                minDist = dist;
                best = c;
            }
        }

        return best;
    }

    private void applySeparation(double deltaSeconds, List<MinionHealer> allHealers) {
        for (MinionHealer other : allHealers) {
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
