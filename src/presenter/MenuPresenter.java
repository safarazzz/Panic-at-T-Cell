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
 * Menghubungkan MenuView dengan PlayerDAO (Model).
 * Bertanggung jawab menangani alur 2 halaman Menu Utama (Home & Leaderboard) sesuai pola MVP:
 * - Halaman Home: Transisi Play ke Leaderboard, Buka Settings, dan Quit.
 * - Halaman Leaderboard: Ambil data tabel dari MySQL, auto-fill username saat baris diklik,
 *   validasi input nama (pemain baru / lama), dan tombol Back kembali ke Home.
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
     * Menginisialisasi event listener untuk interaksi kedua halaman
     */
    private void initListeners() {
        // ==========================================
        // 1. EVENT HALAMAN 1 (HOME SCREEN)
        // ==========================================

        // Tombol PLAY pada Home -> Buka Halaman Leaderboard & Username
        view.addHomePlayListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                loadLeaderboard(); // Muat data terbaru dari MySQL
                view.showLeaderboardPage();
            }
        });

        // Tombol SETTINGS pada Home -> Buka Dialog Pengaturan Suara & Panduan
        view.addHomeSettingsListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                handleSettings();
            }
        });

        // Tombol QUIT pada Home -> Keluar dari aplikasi
        view.addHomeQuitListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                handleQuit();
            }
        });

        // ==========================================
        // 2. EVENT HALAMAN 2 (LEADERBOARD SCREEN)
        // ==========================================

        // Klik Baris Tabel Leaderboard -> Auto-fill Username ke Text Field
        JTable table = view.getTableLeaderboard();
        view.addTableMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    SoundManager.getInstance().playUserClick();
                    // Kolom index 1 adalah Username
                    Object value = table.getValueAt(selectedRow, 1);
                    if (value != null) {
                        view.setUsernameInput(value.toString());
                    }
                }
            }
        });

        // Tombol START GAME pada Leaderboard -> Validasi dan Mulai Game
        view.addStartGameListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                handleStartGame();
            }
        });

        // Tombol BACK pada Leaderboard -> Kembali ke Halaman 1 (Home)
        view.addBackToHomeListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                view.showHomePage();
            }
        });
    }

    /**
     * Memulai dan menampilkan Menu Utama pada Halaman Home
     */
    @Override
    public void start() {
        loadLeaderboard();
        view.showHomePage();
        view.setVisible(true);
        SoundManager.getInstance().playMainMenuBGM();
    }

    /**
     * Memuat daftar pemain dari database MySQL ke tabel Leaderboard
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
                System.out.println("[INFO] Tabel database masih kosong atau MySQL belum di-start.");
            }
        } catch (Exception e) {
            System.err.println("[WARNING] Gagal memuat data database: " + e.getMessage());
            view.showWarning("Tidak dapat terhubung ke MySQL.\n"
                    + "Pastikan XAMPP Control Panel sudah dibuka, modul MySQL sudah di-START,\n"
                    + "dan file dbecowarrior.sql sudah di-import ke phpMyAdmin!");
        }
    }

    /**
     * Membuka Jendela Modal Pengaturan Suara & Panduan Game
     */
    private void handleSettings() {
        JFrame parentFrame = (view instanceof JFrame) ? (JFrame) view : null;
        SettingsDialog dialog = new SettingsDialog(parentFrame);
        dialog.setVisible(true);
    }

    /**
     * Logika eksekusi tombol START GAME pada halaman Leaderboard
     */
    private void handleStartGame() {
        String username = view.getUsernameInput();

        // Validasi: Username tidak boleh kosong
        if (username.isEmpty()) {
            view.showWarning("Silakan masukkan atau pilih username terlebih dahulu!");
            return;
        }

        // Cek apakah pemain sudah terdaftar di database
        Player player = null;
        try {
            player = playerDAO.getPlayerByUsername(username);

            if (player == null) {
                // Pemain baru: simpan ke basis data sesuai spesifikasi tugas
                boolean inserted = playerDAO.insertPlayer(username);
                if (inserted) {
                    player = playerDAO.getPlayerByUsername(username);
                    if (player == null) {
                        player = new Player(username, 1, 0, 10);
                    }
                    loadLeaderboard(); // Segarkan tampilan tabel
                    view.showMessage("Selamat datang agen baru: " + username + "!\nData Anda telah berhasil didaftarkan.", "Pendaftaran Sukses");
                } else {
                    view.showWarning("Gagal mendaftarkan pemain ke basis data. Pastikan MySQL di XAMPP aktif!");
                    return;
                }
            }
        } catch (Exception e) {
            view.showWarning("Koneksi MySQL terputus. Pastikan MySQL di XAMPP sedang berjalan!");
            return;
        }

        // Meluncurkan sesi permainan
        launchGame(player);
    }

    /**
     * Transisi ke Layar Permainan
     */
    private void launchGame(Player player) {
        System.out.println("[INFO] Memulai permainan untuk agen: " + player.getUsername()
                + " | Level: " + player.getAchievement()
                + " | Skor: " + player.getDestroyer()
                + " | Firepower: " + player.getFire());

        // Hentikan musik Main Menu sebelum masuk arena permainan
        SoundManager.getInstance().stopBGM();

        // Sembunyikan Menu Utama
        view.setVisible(false);

        // Buat Model, View, dan Presenter untuk Gameplay melalui kontrak
        GameState gameState = new GameState(player);
        KontrakViewGame gameView = new GameView();

        KontrakPresenterGame gamePresenter = new GamePresenter(gameView, gameState, playerDAO, new Runnable() {
            @Override
            public void run() {
                // Callback saat game selesai / Save & Quit:
                // Segarkan leaderboard, buka kembali Menu Utama, dan putar musik Main Menu
                loadLeaderboard();
                view.setVisible(true);
                view.showLeaderboardPage();
                SoundManager.getInstance().playMainMenuBGM();
            }
        });

        // Jalankan Game Loop 60 FPS
        gamePresenter.start();
    }

    /**
     * Logika eksekusi tombol Quit
     */
    private void handleQuit() {
        SoundManager.getInstance().stopAll();
        DBConnection.closeConnection();
        System.out.println("[INFO] Aplikasi ditutup dengan bersih.");
        System.exit(0);
    }
}
