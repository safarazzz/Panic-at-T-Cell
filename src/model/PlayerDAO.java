package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * PlayerDAO (Data Access Object)
 * Handles all CRUD operations on the tachievement table in the dbecowarrior database.
 * Includes an in-memory fallback cache when MySQL is offline so the leaderboard and session progress keep working.
 */
public class PlayerDAO implements KontrakModelMenu {

    // In-memory fallback cache used when MySQL is offline
    private static final List<Player> offlineCache = new ArrayList<>();

    static {
        offlineCache.add(new Player("CellCommander", 5, 12500, 35));
        offlineCache.add(new Player("ImmunoAgent", 4, 8900, 25));
        offlineCache.add(new Player("LeukoHero", 3, 5600, 20));
        offlineCache.add(new Player("MacroFighter", 2, 3200, 15));
        offlineCache.add(new Player("NanoDefender", 1, 1400, 10));
    }

    @Override
    public List<Player> getAllPlayers() {
        List<Player> list = new ArrayList<>();
        String query = "SELECT username, achievement, destroyer, fire FROM tachievement ORDER BY achievement DESC, destroyer DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Player p = new Player(
                    rs.getString("username"),
                    rs.getInt("achievement"),
                    rs.getInt("destroyer"),
                    rs.getInt("fire")
                );
                list.add(p);
            }
            return list;
        } catch (Exception e) {
            System.err.println("[WARNING] MySQL offline / failed to read leaderboard: " + e.getMessage());
        }

        // Fallback when MySQL is offline: return the offlineCache sorted by level and score
        List<Player> fallback = new ArrayList<>(offlineCache);
        fallback.sort(Comparator.comparingInt(Player::getAchievement)
                .thenComparingInt(Player::getDestroyer)
                .reversed());
        return fallback;
    }

    @Override
    public Player getPlayerByUsername(String username) {
        String query = "SELECT username, achievement, destroyer, fire FROM tachievement WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Player(
                        rs.getString("username"),
                        rs.getInt("achievement"),
                        rs.getInt("destroyer"),
                        rs.getInt("fire")
                    );
                }
            }
            return null;
        } catch (Exception e) {
            System.err.println("[WARNING] MySQL offline while searching for player '" + username + "': " + e.getMessage());
        }

        // Fallback lookup in offlineCache
        for (Player p : offlineCache) {
            if (p.getUsername().equalsIgnoreCase(username)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public boolean insertPlayer(String username) {
        String query = "INSERT IGNORE INTO tachievement (username, achievement, destroyer, fire) VALUES (?, 1, 0, 10)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println("[WARNING] MySQL offline / failed to insert '" + username + "': " + e.getMessage());
            // Save into offlineCache so offline sessions continue smoothly
            if (getOfflinePlayer(username) == null) {
                offlineCache.add(new Player(username, 1, 0, 10));
            }
            return true;
        }
    }

    /**
     * Saves the player's progress to MySQL using an UPSERT (INSERT ... ON DUPLICATE KEY UPDATE)
     * so both new and existing players are always persisted.
     */
    @Override
    public boolean updateGameResult(String username, int sessionLevel, int totalScore, int sessionFire) {
        String query = "INSERT INTO tachievement (username, achievement, destroyer, fire) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "achievement = GREATEST(achievement, VALUES(achievement)), "
                + "destroyer = GREATEST(destroyer, VALUES(destroyer)), "
                + "fire = GREATEST(fire, VALUES(fire))";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);
            ps.setInt(2, sessionLevel);
            ps.setInt(3, totalScore);
            ps.setInt(4, sessionFire);

            ps.executeUpdate();
            System.out.println("progress saved (" + username + ").");
            return true;
        } catch (Exception e) {
            System.err.println("[WARNING] MySQL offline / failed to save data for '" + username + "': " + e.getMessage());
            // Update offlineCache so the local leaderboard still reflects progress during this session
            Player cached = getOfflinePlayer(username);
            if (cached == null) {
                offlineCache.add(new Player(username, sessionLevel, totalScore, sessionFire));
            } else {
                cached.setAchievement(Math.max(cached.getAchievement(), sessionLevel));
                cached.setDestroyer(Math.max(cached.getDestroyer(), totalScore));
                cached.setFire(Math.max(cached.getFire(), sessionFire));
            }
            return false;
        }
    }

    private Player getOfflinePlayer(String username) {
        for (Player p : offlineCache) {
            if (p.getUsername().equalsIgnoreCase(username)) {
                return p;
            }
        }
        return null;
    }
}
