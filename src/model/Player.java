package model;

/**
 * Player
 * Entitas model yang merepresentasikan data pemain dari tabel tachievement.
 * Menerapkan prinsip Enkapsulasi (data hiding) dengan atribut private dan getter/setter.
 * 
 * Pemetaan Atribut Sesuai Kesepakatan:
 * - username    : Nama agen sel imun (Primary Key)
 * - achievement : Level/wave tertinggi yang dicapai pemain
 * - destroyer   : Total skor akhir pemain
 * - fire        : Kapasitas peluru player & attack power minion penyerang (dapat ditambah via power-up)
 */
public class Player {
    private String username;
    private int achievement;
    private int destroyer;
    private int fire;

    // Konstruktor default
    public Player() {
        this.username = "";
        this.achievement = 1;
        this.destroyer = 0;
        this.fire = 10;
    }

    // Konstruktor parameter lengkap
    public Player(String username, int achievement, int destroyer, int fire) {
        this.username = username;
        this.achievement = achievement;
        this.destroyer = destroyer;
        this.fire = fire;
    }

    // Getter dan Setter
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

