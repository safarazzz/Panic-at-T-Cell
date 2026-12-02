package model;

/**
 * PlayerHero
 * Immune Cell Commander controlled by the player using W A S D.
 * Fires projectiles toward mouse clicks that can damage/kill enemies as well as heal infected cells.
 * Supports 4 facing directions (DOWN, UP, LEFT, RIGHT) for directional walking animations.
 */
public class PlayerHero extends GameObject {

    public enum Facing {
        DOWN, UP, LEFT, RIGHT
    }

    private boolean movingUp;
    private boolean movingDown;
    private boolean movingLeft;
    private boolean movingRight;
    private Facing facing;
    private double shootCooldown;
    private static final double SHOOT_DELAY = 0.25; // Maximum 4 shots per second

    public PlayerHero(double x, double y) {
        super(x, y, 36, 36, 165.0); // Tactical movement speed (165 px/sec)
        this.facing = Facing.DOWN;
        this.shootCooldown = 0;
    }

    public Facing getFacing() {
        return facing;
    }

    public void setMovingUp(boolean movingUp) {
        this.movingUp = movingUp;
        if (movingUp) facing = Facing.UP;
    }

    public void setMovingDown(boolean movingDown) {
        this.movingDown = movingDown;
        if (movingDown) facing = Facing.DOWN;
    }

    public void setMovingLeft(boolean movingLeft) {
        this.movingLeft = movingLeft;
        if (movingLeft) facing = Facing.LEFT;
    }

    public void setMovingRight(boolean movingRight) {
        this.movingRight = movingRight;
        if (movingRight) facing = Facing.RIGHT;
    }

    public boolean isMoving() {
        return movingUp || movingDown || movingLeft || movingRight;
    }

    public void resetMovement() {
        this.movingUp = false;
        this.movingDown = false;
        this.movingLeft = false;
        this.movingRight = false;
    }

    public boolean canShoot() {
        return shootCooldown <= 0;
    }

    public void resetShootCooldown() {
        this.shootCooldown = SHOOT_DELAY;
    }

    public void update(double deltaSeconds) {
        if (shootCooldown > 0) {
            shootCooldown -= deltaSeconds;
        }

        double moveX = 0;
        double moveY = 0;

        if (movingUp) moveY -= 1;
        if (movingDown) moveY += 1;
        if (movingLeft) moveX -= 1;
        if (movingRight) moveX += 1;

        // Update facing direction based on active movement keys
        if (movingDown) {
            facing = Facing.DOWN;
        } else if (movingUp) {
            facing = Facing.UP;
        } else if (movingRight) {
            facing = Facing.RIGHT;
        } else if (movingLeft) {
            facing = Facing.LEFT;
        }

        // Normalize diagonal movement vector so diagonal speed matches cardinal speed
        if (moveX != 0 && moveY != 0) {
            double length = Math.sqrt(moveX * moveX + moveY * moveY);
            moveX /= length;
            moveY /= length;
        }

        x += moveX * speed * deltaSeconds;
        y += moveY * speed * deltaSeconds;

        // Clamp hero position inside the playable arena boundaries
        x = Math.max(30, Math.min(890, x));
        y = Math.max(75, Math.min(610, y));
    }
}
