package view;

import javax.swing.JTable;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.util.List;

/**
 * KontrakViewMenu
 * Interface kontrak untuk View pada modul Menu & Leaderboard (diimplementasikan oleh MenuView).
 * Bebas dari ketergantungan package model.
 */
public interface KontrakViewMenu {
    void showHomePage();
    void showLeaderboardPage();
    void setVisible(boolean visible);

    String getUsernameInput();
    void setUsernameInput(String username);
    JTable getTableLeaderboard();
    void setTableData(List<Object[]> rows);

    void addHomePlayListener(ActionListener listener);
    void addHomeSettingsListener(ActionListener listener);
    void addHomeQuitListener(ActionListener listener);
    void addStartGameListener(ActionListener listener);
    void addBackToHomeListener(ActionListener listener);
    void addTableMouseListener(MouseAdapter adapter);

    void showWarning(String message);
    void showMessage(String message, String title);
}
