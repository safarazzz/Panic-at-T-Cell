/*
 * Saya Faridchi Trianda Safaraz dengan NIM 2506827 mengerjakan Tugas Masa Depan
 * dalam mata kuliah Desain dan Pemrograman Berorientasi Objek untuk keberkahanNya
 * maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
 */

import model.KontrakModelMenu;
import model.PlayerDAO;
import presenter.KontrakPresenterMenu;
import presenter.MenuPresenter;
import view.KontrakViewMenu;
import view.MenuView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main
 * Titik masuk (entry point) utama aplikasi "Panic at T-Cell!" (TMD DPBO).
 * Bertindak sebagai perakit awal komponen Model, View, dan Presenter (MVP) melalui kontrak interface.
 */
public class Main {
    public static void main(String[] args) {
        // Menjalankan antarmuka Swing di dalam Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Gunakan cross-platform look and feel agar konsisten di semua sistem operasi
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception ignored) {
                }

                // Inisialisasi komponen arsitektur MVP melalui kontrak
                KontrakModelMenu playerDAO = new PlayerDAO();
                KontrakViewMenu menuView = new MenuView();
                KontrakPresenterMenu menuPresenter = new MenuPresenter(menuView, playerDAO);

                // Mulai aplikasi
                menuPresenter.start();
            }
        });
    }
}

