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
 * Entry point of the "Panic at T-Cell!" application (TMD DPBO).
 * Wires together the initial Model, View, and Presenter (MVP) components through their contract interfaces.
 */
public class Main {
    public static void main(String[] args) {
        // Launch the Swing GUI on the Event Dispatch Thread (EDT) for thread safety
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Use the cross-platform look and feel for consistent rendering across OSes
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception ignored) {
                }

                // Initialize MVP components via their contract interfaces
                KontrakModelMenu playerDAO = new PlayerDAO();
                KontrakViewMenu menuView = new MenuView();
                KontrakPresenterMenu menuPresenter = new MenuPresenter(menuView, playerDAO);

                // Start the application and show the Home menu
                menuPresenter.start();
            }
        });
    }
}
