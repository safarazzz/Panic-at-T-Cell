package presenter;

import model.DBConnection;
import model.GameState;
import model.KontrakModelMenu;
import model.Player;
import view.GameView;
import view.KontrakViewGame;
import view.KontrakViewMenu;
import view.SettingsDialog;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * MenuPresenter
 * Connects MenuView with PlayerDAO (Model).
 * Responsible for handling the 2-page Main Menu flow (Home & Leaderboard) following the MVP pattern:
 * - Home Page: Transition Play to Leaderboard, open Settings, and Quit.
 * - Leaderboard Page: Fetch table data from MySQL, auto-fill username on row click,
 *   validate name input (new / existing player), and Back button to return Home.
 */
public class MenuPresenter implements KontrakPresenterMenu {

    private final KontrakViewMenu view;
    private final KontrakModelMenu playerDAO;

    public MenuPresenter(KontrakViewMenu view, KontrakModelMenu playerDAO) {
        this.view = view;
        this.playerDAO = playerDAO;
        initListeners();
    }

    /**
     * Initializes event listeners for both pages' interactions
     */
    private void initListeners() {
        // ==========================================
        // 1. PAGE 1 EVENTS (HOME SCREEN)
        // ==========================================

        // PLAY button on Home -> Open Leaderboard & Username page
        view.addHomePlayListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                loadLeaderboard(); // Load latest data from MySQL
                view.showLeaderboardPage();
            }
        });

        // SETTINGS button on Home -> Open Sound & Guide Settings Dialog
        view.addHomeSettingsListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                handleSettings();
            }
        });

        // QUIT button on Home -> Exit the application
        view.addHomeQuitListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                handleQuit();
            }
        });

        // ==========================================
        // 2. PAGE 2 EVENTS (LEADERBOARD SCREEN)
        // ==========================================

        // Leaderboard Table Row Click -> Auto-fill Username into Text Field
        JTable table = view.getTableLeaderboard();
        view.addTableMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    SoundManager.getInstance().playUserClick();
                    // Column index 1 is Username
                    Object value = table.getValueAt(selectedRow, 1);
                    if (value != null) {
                        view.setUsernameInput(value.toString());
                    }
                }
            }
        });

        // START GAME button on Leaderboard -> Validate and Start Game
        view.addStartGameListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                handleStartGame();
            }
        });

        // BACK button on Leaderboard -> Return to Page 1 (Home)
        view.addBackToHomeListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                view.showHomePage();
            }
        });
    }

    /**
     * Starts and displays the Main Menu on the Home Page
     */
    @Override
    public void start() {
        loadLeaderboard();
        view.showHomePage();
        view.setVisible(true);
        SoundManager.getInstance().playMainMenuBGM();
    }

    /**
     * Loads the player list from the MySQL database into the Leaderboard table
     */
    public void loadLeaderboard() {
        try {
            List<Player> players = playerDAO.getAllPlayers();
            List<Object[]> rows = new ArrayList<>();
            int rank = 1;
            for (Player p : players) {
                rows.add(new Object[]{
                    "#" + rank++,
                    p.getUsername(),
                    p.getAchievement(),
                    p.getDestroyer(),
                    p.getFire()
                });
            }
            view.setTableData(rows);

            if (players.isEmpty()) {
                System.out.println("leaderboard is empty.");
            }
        } catch (Exception e) {
            System.err.println("[WARNING] Gagal memuat data database: " + e.getMessage());
            view.showWarning("Unable to connect to MySQL.\n"
                    + "Make sure XAMPP Control Panel is open, MySQL is STARTED,\n"
                    + "and dbecowarrior.sql has been imported into phpMyAdmin!");
        }
    }

    /**
     * Opens the Sound & Game Guide Settings Modal Dialog
     */
    private void handleSettings() {
        JFrame parentFrame = (view instanceof JFrame) ? (JFrame) view : null;
        SettingsDialog dialog = new SettingsDialog(parentFrame);
        dialog.setVisible(true);
    }

    /**
     * Execution logic for the START GAME button on the Leaderboard page
     */
    private void handleStartGame() {
        String username = view.getUsernameInput();

        // Validation: Username must not be empty
        if (username.isEmpty()) {
            view.showWarning("Please enter or select a username first!");
            return;
        }

        // Check if the player is already registered in the database
        Player player = null;
        try {
            player = playerDAO.getPlayerByUsername(username);

            if (player == null) {
                // New player: save to database per task specification
                boolean inserted = playerDAO.insertPlayer(username);
                if (inserted) {
                    player = playerDAO.getPlayerByUsername(username);
                    if (player == null) {
                        player = new Player(username, 1, 0, 10);
                    }
                    loadLeaderboard(); // Refresh table display
                    view.showMessage("Welcome, new agent: " + username + "!\nYour profile has been registered.", "Registration Success");
                } else {
                    view.showWarning("Failed to register player to database. Make sure MySQL in XAMPP is active!");
                    return;
                }
            }
        } catch (Exception e) {
            view.showWarning("MySQL connection lost. Please make sure MySQL in XAMPP is running!");
            return;
        }

        // Launch game session
        launchGame(player);
    }

    /**
     * Transition to the Game Screen
     */
    private void launchGame(Player player) {
        System.out.println("starting game as " + player.getUsername() + "..");

        // Stop Main Menu music before entering the game arena
        SoundManager.getInstance().stopBGM();

        // Hide Main Menu
        view.setVisible(false);

        // Create Model, View, and Presenter for Gameplay via contracts
        GameState gameState = new GameState(player);
        KontrakViewGame gameView = new GameView();

        KontrakPresenterGame gamePresenter = new GamePresenter(gameView, gameState, playerDAO, new Runnable() {
            @Override
            public void run() {
                // Callback when game ends / Save & Quit:
                // Refresh leaderboard, reopen Main Menu, and play Main Menu music
                loadLeaderboard();
                view.setVisible(true);
                view.showLeaderboardPage();
                SoundManager.getInstance().playMainMenuBGM();
            }
        });

        // Start 60 FPS Game Loop
        gamePresenter.start();
    }

    /**
     * Execution logic for the Quit button
     */
    private void handleQuit() {
        SoundManager.getInstance().stopAll();
        DBConnection.closeConnection();
        System.out.println("game closed.");
        System.exit(0);
    }
}
