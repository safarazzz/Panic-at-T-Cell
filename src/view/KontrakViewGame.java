package view;

import java.awt.event.KeyListener;
import java.awt.event.MouseListener;

/**
 * KontrakViewGame
 * Interface kontrak untuk View pada modul Gameplay (diimplementasikan oleh GameView).
 * Bebas dari ketergantungan package model.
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
