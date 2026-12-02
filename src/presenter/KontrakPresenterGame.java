package presenter;

/**
 * KontrakPresenterGame
 * Contract interface for the Gameplay Presenter layer (implemented by GamePresenter).
 */
public interface KontrakPresenterGame {
    void start();
    void stop();
    void saveProgressToDatabase();
}
