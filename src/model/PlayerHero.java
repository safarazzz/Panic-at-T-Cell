package model;

/**
 * PlayerHero
 * Komandan Sel Imun (Karakter yang digerakkan pemain dengan W A S D).
 * Menembakkan proyektil ke arah klik mouse yang dapat melukai/membunuh musuh sekaligus menyembuhkan sel terinfeksi.
 * Mendukung 4 arah hadap (Facing: DOWN, UP, LEFT, RIGHT) dengan sprite masing-masing.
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
    private static final double SHOOT_DELAY = 0.25; // 4 tembakan per detik

    public PlayerHero(double x, double y) {
        super(x, y, 36, 36, 165.0); // Pace gerak lebih tenang & taktis (165 px/detik)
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

        // Tentukan arah hadap berdasarkan pergerakan yang sedang aktif
        if (movingDown) {
            facing = Facing.DOWN;
        } else if (movingUp) {
            facing = Facing.UP;
        } else if (movingRight) {
            facing = Facing.RIGHT;
        } else if (movingLeft) {
            facing = Facing.LEFT;
        }

        // Normalisasi vektor diagonal agar kecepatan serong tidak lebih cepat
        if (moveX != 0 && moveY != 0) {
            double length = Math.sqrt(moveX * moveX + moveY * moveY);
            moveX /= length;
            moveY /= length;
        }

        x += moveX * speed * deltaSeconds;
        y += moveY * speed * deltaSeconds;

        // Batasi di dalam batas arena permainan (Arena boundaries)
        x = Math.max(30, Math.min(890, x));
        y = Math.max(75, Math.min(610, y));
    }
}
