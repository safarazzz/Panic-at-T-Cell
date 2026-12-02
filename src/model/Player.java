package model;

/**
 * Player
 * Model entity representing a player record from the tachievement table.
 * Applies Encapsulation (private fields with public getters and setters).
 *
 * Attribute mapping:
 * - username    : Immune agent name (Primary Key)
 * - achievement : Highest level reached by the player
 * - destroyer   : Total accumulated score
 * - fire        : Player ammo capacity & fighter minion attack power (upgradeable via power-ups)
 */
public class Player {
    private String username;
    private int achievement;
    private int destroyer;
    private int fire;

    // Default constructor
    public Player() {
        this.username = "";
        this.achievement = 1;
        this.destroyer = 0;
        this.fire = 10;
    }

    // Full parameterized constructor
    public Player(String username, int achievement, int destroyer, int fire) {
        this.username = username;
        this.achievement = achievement;
        this.destroyer = destroyer;
        this.fire = fire;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getAchievement() {
        return achievement;
    }

    public void setAchievement(int achievement) {
        this.achievement = achievement;
    }

    public int getDestroyer() {
        return destroyer;
    }

    public void setDestroyer(int destroyer) {
        this.destroyer = destroyer;
    }

    public int getFire() {
        return fire;
    }

    public void setFire(int fire) {
        this.fire = fire;
    }

    @Override
    public String toString() {
        return "Player{" +
                "username='" + username + '\'' +
                ", achievement(Level)=" + achievement +
                ", destroyer(Score)=" + destroyer +
                ", fire(Firepower)=" + fire +
                '}';
    }
}
