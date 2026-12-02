package model;

/**
 * BunkerCore
 * Central Lymph Node base in the middle of the arena.
 * Serves as the spawn hub for the player commander and allied minions.
 */
public class BunkerCore extends GameObject {

    public BunkerCore(double x, double y) {
        // Stationary at the center of the arena
        super(x - 38, y - 38, 76, 76, 0);
    }
}
