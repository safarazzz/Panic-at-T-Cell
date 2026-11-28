package view;

import presenter.SoundManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * SettingsDialog
 * Jendela dialog modal dengan 2 halaman CardLayout:
 * 1. SETTINGS : Pengaturan Volume (Master, BGM, SFX, Mute), Panduan, dan Kontrol.
 * 2. CREDITS  : Daftar atribusi aset open-source & pixel art (BGM, SFX, Visual).
 */
public class SettingsDialog extends JDialog {

    private static final String CARD_SETTINGS = "CARD_SETTINGS";
    private static final String CARD_CREDITS  = "CARD_CREDITS";

    private CardLayout cardLayout;
    private JPanel cardContainer;

    public SettingsDialog(JFrame parent) {
        super(parent, "SETTINGS", true);
        initComponents();
    }

    private void initComponents() {
        setSize(520, 630);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        getContentPane().setBackground(MenuView.COLOR_BG);
        setLayout(new BorderLayout());

        SoundManager sm = SoundManager.getInstance();
        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        cardContainer.setBackground(MenuView.COLOR_BG);

        cardContainer.add(createSettingsPanel(sm), CARD_SETTINGS);
        cardContainer.add(createCreditsPanel(sm), CARD_CREDITS);

        add(cardContainer, BorderLayout.CENTER);
        cardLayout.show(cardContainer, CARD_SETTINGS);
    }

    private JPanel createSettingsPanel(SoundManager sm) {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(MenuView.COLOR_BG);
        contentPanel.setBorder(new EmptyBorder(18, 30, 18, 30));

        // 1. JUDUL UTAMA (RATA TENGAH)
        JLabel lblMainTitle = new JLabel("SETTINGS", SwingConstants.CENTER);
        lblMainTitle.setFont(MenuView.fontTitleMedium != null ? MenuView.fontTitleMedium.deriveFont(26f) : new Font("SansSerif", Font.BOLD, 22));
        lblMainTitle.setForeground(MenuView.COLOR_KUNING_MENUA);
        lblMainTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(lblMainTitle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        // 2. SUBJUDUL VOLUME (RATA TENGAH)
        JLabel lblVolumeTitle = new JLabel("VOLUME", SwingConstants.CENTER);
        lblVolumeTitle.setFont(MenuView.fontHud != null ? MenuView.fontHud.deriveFont(16f) : new Font("SansSerif", Font.BOLD, 15));
        lblVolumeTitle.setForeground(MenuView.COLOR_TEXT);
        lblVolumeTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(lblVolumeTitle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 6)));

        // Kontrol Volume: Master, BGM, SFX, + 1 Checkbox Mute
        JPanel volumeBox = new JPanel(new GridBagLayout());
        volumeBox.setBackground(new Color(0x35, 0x22, 0x27));
        volumeBox.setBorder(new EmptyBorder(10, 14, 10, 14));

        GridBagConstraints vg = new GridBagConstraints();
        vg.insets = new Insets(3, 6, 3, 6);
        vg.fill = GridBagConstraints.HORIZONTAL;

        JSlider sliderMaster = createVolumeSlider(sm.getMasterVolume(), !sm.isMuted());
        JLabel lblMasterVal = createVolumeValLabel(sm.getMasterVolume());
        sliderMaster.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int val = sliderMaster.getValue();
                lblMasterVal.setText(val + "%");
                sm.setMasterVolume(val);
            }
        });

        JSlider sliderBgm = createVolumeSlider(sm.getBgmVolume(), !sm.isMuted());
        JLabel lblBgmVal = createVolumeValLabel(sm.getBgmVolume());
        sliderBgm.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int val = sliderBgm.getValue();
                lblBgmVal.setText(val + "%");
                sm.setBgmVolume(val);
            }
        });

        JSlider sliderSfx = createVolumeSlider(sm.getSfxVolume(), !sm.isMuted());
        JLabel lblSfxVal = createVolumeValLabel(sm.getSfxVolume());
        sliderSfx.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int val = sliderSfx.getValue();
                lblSfxVal.setText(val + "%");
                sm.setSfxVolume(val);
            }
        });

        JCheckBox chkMute = new JCheckBox("Mute Semua Suara", sm.isMuted());
        chkMute.setBackground(new Color(0x35, 0x22, 0x27));
        chkMute.setForeground(MenuView.COLOR_TEXT);
        chkMute.setFont(MenuView.fontNormal != null ? MenuView.fontNormal.deriveFont(12.5f) : new Font("SansSerif", Font.PLAIN, 12));
        chkMute.setFocusPainted(false);
        chkMute.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sm.playUserClick();
                boolean muteState = chkMute.isSelected();
                sm.setMuted(muteState);
                sliderMaster.setEnabled(!muteState);
                sliderBgm.setEnabled(!muteState);
                sliderSfx.setEnabled(!muteState);
            }
        });

        addVolumeRow(volumeBox, vg, 0, "Master", sliderMaster, lblMasterVal);
        addVolumeRow(volumeBox, vg, 1, "BGM", sliderBgm, lblBgmVal);
        addVolumeRow(volumeBox, vg, 2, "SFX", sliderSfx, lblSfxVal);

        vg.gridx = 0;
        vg.gridy = 3;
        vg.gridwidth = 3;
        vg.anchor = GridBagConstraints.CENTER;
        volumeBox.add(chkMute, vg);

        contentPanel.add(volumeBox);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        // 3. SUBJUDUL PANDUAN (RATA TENGAH)
        JLabel lblGuideTitle = new JLabel("PANDUAN", SwingConstants.CENTER);
        lblGuideTitle.setFont(MenuView.fontHud != null ? MenuView.fontHud.deriveFont(16f) : new Font("SansSerif", Font.BOLD, 15));
        lblGuideTitle.setForeground(MenuView.COLOR_TEXT);
        lblGuideTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(lblGuideTitle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 6)));

        JPanel guideBox = new JPanel();
        guideBox.setLayout(new BoxLayout(guideBox, BoxLayout.Y_AXIS));
        guideBox.setBackground(new Color(0x35, 0x22, 0x27));
        guideBox.setBorder(new EmptyBorder(8, 15, 8, 15));

        guideBox.add(createShortLabel("• Lindungi seluruh sel tubuh dari racun bakteri."));
        guideBox.add(createShortLabel("• Sembuhkan sel terinfeksi sebelum sel mati nekrosis."));
        guideBox.add(createShortLabel("• Basmi bakteri dan ambil kapsul penguat serangan."));
        contentPanel.add(guideBox);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        // 4. SUBJUDUL KONTROL (RATA TENGAH)
        JLabel lblControlTitle = new JLabel("KONTROL", SwingConstants.CENTER);
        lblControlTitle.setFont(MenuView.fontHud != null ? MenuView.fontHud.deriveFont(16f) : new Font("SansSerif", Font.BOLD, 15));
        lblControlTitle.setForeground(MenuView.COLOR_TEXT);
        lblControlTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(lblControlTitle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 6)));

        JPanel controlBox = new JPanel(new GridLayout(6, 2, 8, 4));
        controlBox.setBackground(new Color(0x35, 0x22, 0x27));
        controlBox.setBorder(new EmptyBorder(8, 15, 8, 15));

        addControlRow(controlBox, "W A S D", "Gerak Komandan");
        addControlRow(controlBox, "Tombol Q", "Minion Pemadam");
        addControlRow(controlBox, "Tombol E", "Minion Penyerang");
        addControlRow(controlBox, "Klik Mouse", "Semprot Penawar");
        addControlRow(controlBox, "Tombol R", "Reload Peluru");
        addControlRow(controlBox, "ESC / SPACE", "Pause & Settings");

        contentPanel.add(controlBox);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 16)));

        // 5. TOMBOL CREDITS & TUTUP
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttonRow.setBackground(MenuView.COLOR_BG);

        JButton btnCredits = createActionButton("CREDITS", MenuView.COLOR_ABU_KHAKI);
        btnCredits.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sm.playUserClick();
                setTitle("CREDITS");
                cardLayout.show(cardContainer, CARD_CREDITS);
            }
        });

        JButton btnClose = createActionButton("TUTUP", MenuView.COLOR_SAGE_KUSAM);
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sm.playUserClick();
                dispose();
            }
        });

        buttonRow.add(btnCredits);
        buttonRow.add(btnClose);
        contentPanel.add(buttonRow);

        return contentPanel;
    }

    private static class CreditDecoSprite {
        final BufferedImage image;
        final int x, y, size;
        final double angle;

        CreditDecoSprite(BufferedImage image, int x, int y, int size, double angle) {
            this.image = image;
            this.x = x;
            this.y = y;
            this.size = size;
            this.angle = angle;
        }
    }

    private BufferedImage loadSprite(String path) {
        try {
            File f = new File(path);
            if (f.exists()) {
                return ImageIO.read(f);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private JPanel createCreditsPanel(SoundManager sm) {
        BufferedImage sprAttacker = loadSprite("assets/images/character/minion_attacker.png");
        BufferedImage sprHealer   = loadSprite("assets/images/character/minion_pemadam.png");
        BufferedImage sprEnemy    = loadSprite("assets/images/character/enemy.png");

        // Siapkan posisi acak di area pinggir/sekitar panel Credits agar ramai tanpa menutupi teks
        List<CreditDecoSprite> decos = new ArrayList<>();
        Random rand = new Random();
        BufferedImage[] pool = new BufferedImage[]{sprAttacker, sprHealer, sprEnemy, sprAttacker, sprHealer, sprEnemy};
        // 6 zona aman di sekitar teks & kotak kredit (kiri atas, kanan atas, kiri tengah, kanan tengah, kiri bawah, kanan bawah)
        int[][] baseZones = {
            {28, 26},
            {442, 26},
            {18, 240},
            {454, 245},
            {32, 498},
            {440, 496}
        };
        for (int i = 0; i < baseZones.length; i++) {
            BufferedImage img = pool[i];
            if (img != null) {
                int rx = baseZones[i][0] + rand.nextInt(15) - 7;
                int ry = baseZones[i][1] + rand.nextInt(25) - 12;
                int size = 34 + rand.nextInt(7); // 34..40 px
                double angle = Math.toRadians(rand.nextInt(37) - 18); // -18°..+18°
                decos.add(new CreditDecoSprite(img, rx, ry, size, angle));
            }
        }

        JPanel creditsPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                for (CreditDecoSprite d : decos) {
                    Graphics2D gChar = (Graphics2D) g2d.create();
                    gChar.rotate(d.angle, d.x + d.size / 2.0, d.y + d.size / 2.0);
                    gChar.drawImage(d.image, d.x, d.y, d.size, d.size, null);
                    gChar.dispose();
                }
                g2d.dispose();
            }
        };
        creditsPanel.setLayout(new BoxLayout(creditsPanel, BoxLayout.Y_AXIS));
        creditsPanel.setBackground(MenuView.COLOR_BG);
        creditsPanel.setBorder(new EmptyBorder(22, 30, 22, 30));

        // Judul CREDITS
        JLabel lblTitle = new JLabel("CREDITS", SwingConstants.CENTER);
        lblTitle.setFont(MenuView.fontTitleMedium != null ? MenuView.fontTitleMedium.deriveFont(26f) : new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(MenuView.COLOR_KUNING_MENUA);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        creditsPanel.add(lblTitle);
        creditsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Teks Pembuka (di-wrap 2 baris agar rata tengah rapi tanpa terpotong)
        JLabel lblThanks1 = createCreditLine("Special thanks to the open-source & pixel art", MenuView.COLOR_TEXT, false);
        JLabel lblThanks2 = createCreditLine("community for the amazing free assets.", MenuView.COLOR_TEXT, false);
        creditsPanel.add(lblThanks1);
        creditsPanel.add(lblThanks2);
        creditsPanel.add(Box.createRigidArea(new Dimension(0, 16)));

        // Kotak Daftar Kredit
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(new Color(0x35, 0x22, 0x27));
        box.setBorder(new EmptyBorder(16, 20, 16, 20));
        box.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Sounds and BGM
        box.add(createCreditLine("Sounds and BGM :", MenuView.COLOR_KUNING_MENUA, true));
        box.add(Box.createRigidArea(new Dimension(0, 6)));

        box.add(createCreditLine("BGM :", MenuView.COLOR_SAGE_KUSAM, true));
        box.add(createCreditLine("Adventure Chiptunes - Stealth", MenuView.COLOR_TEXT, false));
        box.add(createCreditLine("RoccoW - Party's Cancelled", MenuView.COLOR_TEXT, false));
        box.add(Box.createRigidArea(new Dimension(0, 10)));

        box.add(createCreditLine("Sound Effects :", MenuView.COLOR_SAGE_KUSAM, true));
        box.add(createCreditLine("NCSFX", MenuView.COLOR_TEXT, false));
        box.add(createCreditLine("Eccentric Sounds", MenuView.COLOR_TEXT, false));
        box.add(createCreditLine("hopefulsham", MenuView.COLOR_TEXT, false));
        box.add(createCreditLine("nick080989", MenuView.COLOR_TEXT, false));
        box.add(Box.createRigidArea(new Dimension(0, 14)));

        // Visual and Sprites
        box.add(createCreditLine("Visual and Sprites :", MenuView.COLOR_KUNING_MENUA, true));
        box.add(Box.createRigidArea(new Dimension(0, 4)));
        box.add(createCreditLine("AxulArt", MenuView.COLOR_TEXT, false));
        box.add(createCreditLine("bdragon1727", MenuView.COLOR_TEXT, false));

        creditsPanel.add(box);
        creditsPanel.add(Box.createVerticalGlue());
        creditsPanel.add(Box.createRigidArea(new Dimension(0, 18)));

        // Tombol KEMBALI & TUTUP
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttonRow.setBackground(MenuView.COLOR_BG);

        JButton btnBack = createActionButton("KEMBALI", MenuView.COLOR_ABU_KHAKI);
        btnBack.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sm.playUserClick();
                setTitle("SETTINGS");
                cardLayout.show(cardContainer, CARD_SETTINGS);
            }
        });

        JButton btnClose = createActionButton("TUTUP", MenuView.COLOR_SAGE_KUSAM);
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sm.playUserClick();
                dispose();
            }
        });

        buttonRow.add(btnBack);
        buttonRow.add(btnClose);
        creditsPanel.add(buttonRow);

        return creditsPanel;
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(145, 40));
        btn.setMaximumSize(new Dimension(145, 40));
        btn.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(14f) : new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(MenuView.COLOR_TEXT);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return btn;
    }

    private JLabel createCreditLine(String text, Color color, boolean bold) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        Font base = bold ? MenuView.fontNormalBold : MenuView.fontNormal;
        lbl.setFont(base != null ? base.deriveFont(bold ? 13.5f : 13f) : new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, 13));
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(2, 0, 2, 0));
        return lbl;
    }

    private JSlider createVolumeSlider(int initialVal, boolean enabled) {
        JSlider slider = new JSlider(0, 100, initialVal);
        slider.setPreferredSize(new Dimension(220, 26));
        slider.setBackground(new Color(0x35, 0x22, 0x27));
        slider.setForeground(MenuView.COLOR_ABU_KHAKI);
        slider.setEnabled(enabled);
        return slider;
    }

    private JLabel createVolumeValLabel(int initialVal) {
        JLabel lbl = new JLabel(initialVal + "%");
        lbl.setPreferredSize(new Dimension(42, 20));
        lbl.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(12.5f) : new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(MenuView.COLOR_KUNING_MENUA);
        return lbl;
    }

    private void addVolumeRow(JPanel panel, GridBagConstraints vg, int row, String labelText, JSlider slider, JLabel lblVal) {
        JLabel lblName = new JLabel(labelText);
        lblName.setPreferredSize(new Dimension(62, 20));
        lblName.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(12.5f) : new Font("SansSerif", Font.BOLD, 12));
        lblName.setForeground(MenuView.COLOR_TEXT);

        vg.gridy = row;
        vg.gridwidth = 1;

        vg.gridx = 0;
        vg.weightx = 0;
        panel.add(lblName, vg);

        vg.gridx = 1;
        vg.weightx = 1.0;
        panel.add(slider, vg);

        vg.gridx = 2;
        vg.weightx = 0;
        panel.add(lblVal, vg);
    }

    private JLabel createShortLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(MenuView.fontNormal != null ? MenuView.fontNormal.deriveFont(12f) : new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(MenuView.COLOR_TEXT);
        lbl.setBorder(new EmptyBorder(2, 0, 2, 0));
        return lbl;
    }

    private void addControlRow(JPanel panel, String key, String action) {
        JLabel lblKey = new JLabel(key);
        lblKey.setFont(MenuView.fontNormalBold != null ? MenuView.fontNormalBold.deriveFont(12f) : new Font("SansSerif", Font.BOLD, 12));
        lblKey.setForeground(MenuView.COLOR_KUNING_MENUA);

        JLabel lblAction = new JLabel(action);
        lblAction.setFont(MenuView.fontNormal != null ? MenuView.fontNormal.deriveFont(12f) : new Font("SansSerif", Font.PLAIN, 12));
        lblAction.setForeground(MenuView.COLOR_TEXT);

        panel.add(lblKey);
        panel.add(lblAction);
    }
}
