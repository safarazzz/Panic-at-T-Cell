package model;

import java.awt.Rectangle;

/**
 * GameObject
 * Abstract base class for all entities in the game (OOP Inheritance).
 * Stores shared position, dimensions, movement speed, alive status,
 * distance calculations, and bounding-box collision helpers.
 */
public abstract class GameObject {
    protected double x;
    protected double y;
    protected int width;
    protected int height;
    protected double speed;
    protected boolean alive;

    public GameObject(double x, double y, int width, int height, double speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.alive = true;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public double getCenterX() {
        return x + (width / 2.0);
    }

    public double getCenterY() {
        return y + (height / 2.0);
    }

    /**
     * Computes the Euclidean (straight-line) distance from this object's center to another object's center.
     */
    public double distanceTo(GameObject other) {
        double dx = getCenterX() - other.getCenterX();
        double dy = getCenterY() - other.getCenterY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Computes the Euclidean distance from this object's center to a target coordinate.
     */
    public double distanceTo(double targetX, double targetY) {
        double dx = getCenterX() - targetX;
        double dy = getCenterY() - targetY;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Returns the rectangular hitbox used for collision detection.
     */
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    /**
     * Checks whether this object's hitbox intersects with another alive object's hitbox.
     */
    public boolean collidesWith(GameObject other) {
        if (!this.alive || !other.alive) return false;
        return getBounds().intersects(other.getBounds());
    }
}
