package view;

import java.awt.event.KeyListener;
import java.awt.event.MouseListener;

/**
 * KontrakViewGame
 * Contract interface for the Gameplay View module (implemented by GameView).
 * Free from any dependency on the model package.
 */
public interface KontrakViewGame {
    void setPresenterListeners(KeyListener keyListener, MouseListener mouseListener);
    void setGameOverActions(Runnable onRetry, Runnable onBackToMenu);
    void requestFocusOnCanvas();
    void updateView(GameViewState renderState);
    void showPauseMenu(Runnable onResume, Runnable onSaveAndQuit);
    void setVisible(boolean visible);
    void dispose();
}
