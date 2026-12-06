package view;

import presenter.SoundManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * PauseDialog
 * Pause Menu while gameplay is in progress:
 * - RESUME (Continue playing)
 * - SETTINGS (Opens SettingsDialog to adjust volume/mute & view guide)
 * - SAVE & QUIT (Saves progress to database and returns to Leaderboard)
 */
public class PauseDialog extends JDialog {

    private boolean resumed = false;

    public PauseDialog(JFrame parent, Runnable onSettings, Runnable onSaveAndQuit) {
        super(parent, "GAME PAUSED", true);
        initComponents(parent, onSettings, onSaveAndQuit);
    }

    private void initComponents(JFrame parent, Runnable onSettings, Runnable onSaveAndQuit) {
        setSize(360, 320);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(MenuView.COLOR_BG);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(MenuView.COLOR_BG);
        panel.setBorder(new EmptyBorder(26, 40, 26, 40));

        JLabel lblTitle = new JLabel("GAME PAUSED", SwingConstants.CENTER);
        lblTitle.setFont(MenuView.fontTitleMedium != null ? MenuView.fontTitleMedium.deriveFont(26f) : new Font("SansSerif", Font.BOLD, 24));
        lblTitle.setForeground(MenuView.COLOR_KUNING_MENUA);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 24)));

        // RESUME button
        JButton btnResume = createMenuButton("RESUME", MenuView.COLOR_SAGE_KUSAM);
        btnResume.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                resumed = true;
                dispose();
            }
        });
        panel.add(btnResume);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        // SETTINGS button
        JButton btnSettings = createMenuButton("SETTINGS", MenuView.COLOR_ABU_KHAKI);
        btnSettings.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                if (onSettings != null) {
                    onSettings.run();
                } else {
                    SettingsDialog dlg = new SettingsDialog(parent);
                    dlg.setVisible(true);
                }
            }
        });
        panel.add(btnSettings);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        // SAVE & QUIT button
        JButton btnSaveQuit = createMenuButton("SAVE & QUIT", MenuView.COLOR_MAROON);
        btnSaveQuit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SoundManager.getInstance().playUserClick();
                resumed = false;
                dispose();
                if (onSaveAndQuit != null) {
                    onSaveAndQuit.run();
                }
            }
        });
        panel.add(btnSaveQuit);

        add(panel, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(240, 44));
        btn.setMaximumSize(new Dimension(240, 44));
        btn.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(14f) : new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(MenuView.COLOR_TEXT);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBorder(BorderFactory.createLineBorder(MenuView.COLOR_KUNING_MENUA, 1));
        return btn;
    }

    public boolean isResumed() {
        return resumed;
    }
}

