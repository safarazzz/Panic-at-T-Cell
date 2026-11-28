package model;

import java.awt.Rectangle;

/**
 * GameObject
 * Kelas abstrak induk untuk seluruh entitas permainan (OOP Inheritance & Polymorphism).
 * Menyimpan atribut koordinat, dimensi, kecepatan, dan status hidup.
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
     * Menghitung jarak Euclidean (vektor lurus) ke objek lain
     */
    public double distanceTo(GameObject other) {
        double dx = getCenterX() - other.getCenterX();
        double dy = getCenterY() - other.getCenterY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    public double distanceTo(double targetX, double targetY) {
        double dx = getCenterX() - targetX;
        double dy = getCenterY() - targetY;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Mendapatkan kotak batas untuk deteksi tabrakan (Collision Detection)
     */
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    public boolean collidesWith(GameObject other) {
        if (!this.alive || !other.alive) return false;
        return getBounds().intersects(other.getBounds());
    }
}

