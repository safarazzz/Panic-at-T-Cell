package model;

import java.util.List;

/**
 * KontrakModelMenu
 * Contract interface for the Menu & Leaderboard Model layer (implemented by PlayerDAO).
 */
public interface KontrakModelMenu {
    List<Player> getAllPlayers();
    Player getPlayerByUsername(String username);
    boolean insertPlayer(String username);
    boolean updateGameResult(String username, int sessionLevel, int sessionScore, int sessionFire);
}
