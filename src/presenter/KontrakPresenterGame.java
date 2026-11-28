package presenter;

/**
 * KontrakPresenterGame
 * Interface kontrak untuk Presenter pada modul Gameplay (diimplementasikan oleh GamePresenter).
 */
public interface KontrakPresenterGame {
    void start();
    void stop();
    void saveProgressToDatabase();
}

