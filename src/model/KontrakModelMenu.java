package model;

import java.util.List;

/**
 * KontrakModelMenu
 * Interface kontrak untuk Model pada modul Menu & Leaderboard (diimplementasikan oleh PlayerDAO).
 */
public interface KontrakModelMenu {
    List<Player> getAllPlayers();
    Player getPlayerByUsername(String username);
    boolean insertPlayer(String username);
    boolean updateGameResult(String username, int sessionLevel, int sessionScore, int sessionFire);
}

