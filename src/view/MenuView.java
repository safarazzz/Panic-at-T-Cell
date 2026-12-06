package view;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

/**
 * MenuView
 * Main UI view for "Panic at T-Cell!" with 2 pages (CardLayout).
 * Pure View layer (Strict MVP) implementing KontrakViewMenu without accessing the model package.
 *
 * Home Page Design:
 * - "Panic at T-Cell!" title logo with Minion Attacker sprite perched above the letter "P".
 * - PLAY, SETTINGS, and QUIT buttons centered on screen, with "by r4zz" watermark in the bottom-right corner.
 */
public class MenuView extends JFrame implements KontrakViewMenu {

    // Official Color Palette
    public static final Color COLOR_BG           = new Color(0x2A, 0x1A, 0x1E); // #2A1A1E
    public static final Color COLOR_MAROON       = new Color(0x5C, 0x22, 0x30); // #5C2230
    public static final Color COLOR_ABU_KHAKI    = new Color(0x8A, 0x84, 0x78); // #8A8478
    public static final Color COLOR_KUNING_MENUA = new Color(0xD4, 0xB4, 0x83); // #D4B483
    public static final Color COLOR_SAGE_KUSAM   = new Color(0x6F, 0x8F, 0x72); // #6F8F72
    public static final Color COLOR_TEXT         = new Color(0xED, 0xE4, 0xD3); // #EDE4D3

    // Solid table colors so text always stays sharp and high-contrast
    public static final Color COLOR_TABLE_ROW1   = new Color(0x2A, 0x1A, 0x1E);
    public static final Color COLOR_TABLE_ROW2   = new Color(0x35, 0x22, 0x27);
    public static final Color COLOR_SELECTION    = new Color(0x5C, 0x22, 0x30);

    // CardLayout Card Identifiers
    public static final String CARD_HOME = "PAGE_HOME";
    public static final String CARD_LEADERBOARD = "PAGE_LEADERBOARD";

    // Custom Fonts
    public static Font fontTitleLarge;
    public static Font fontTitleMedium;
    public static Font fontNormal;
    public static Font fontNormalBold;
    public static Font fontHud;

    // Image Assets
    private BufferedImage bgImage;
    private BufferedImage minionAttackerImage;

    static {
        loadCustomFonts();
    }

    private CardLayout cardLayout;
    private JPanel mainContainer;

    // Page 1 Components: Home
    private JButton btnHomePlay;
    private JButton btnHomeSettings;
    private JButton btnHomeQuit;

    // Page 2 Components: Leaderboard
    private JTable tableLeaderboard;
    private DefaultTableModel tableModel;
    private JTextField tfUsername;
    private JButton btnStartGame;
    private JButton btnBackToHome;

    public MenuView() {
        loadImages();
        initComponents();
    }

    /**
     * Loads font files from assets/fonts/ at proportional sizes
     */
    private static void loadCustomFonts() {
        fontTitleLarge = loadFont("assets/fonts/titleandheading.ttf", 36f, Font.BOLD, "SansSerif");
        fontTitleMedium = loadFont("assets/fonts/titleandheading.ttf", 22f, Font.BOLD, "SansSerif");
        fontNormal = loadFont("assets/fonts/normal.ttf", 13f, Font.PLAIN, "SansSerif");
        fontNormalBold = loadFont("assets/fonts/normal.ttf", 13f, Font.BOLD, "SansSerif");
        fontHud = loadFont("assets/fonts/hud.ttf", 16f, Font.BOLD, "SansSerif");
    }

    private static Font loadFont(String path, float size, int style, String fallbackFamily) {
        try {
            File file = new File(path);
            if (file.exists()) {
                Font f = Font.createFont(Font.TRUETYPE_FONT, file);
                return f.deriveFont(style, size);
            }
        } catch (Exception e) {
            System.err.println("[FONT] Gagal memuat font " + path + ", menggunakan font default.");
        }
        return new Font(fallbackFamily, style, (int) size);
    }

    /**
     * Loads background and character sprite image assets
     */
    private void loadImages() {
        try {
            File bgFile = new File("assets/images/ui/background.png");
            if (bgFile.exists()) {
                bgImage = ImageIO.read(bgFile);
            }

            File attackerFile = new File("assets/images/character/minion_attacker.png");
            if (attackerFile.exists()) {
                minionAttackerImage = ImageIO.read(attackerFile);
            }
        } catch (Exception e) {
            System.err.println("[IMG] Gagal memuat aset gambar: " + e.getMessage());
        }
    }

    private void initComponents() {
        setTitle("Panic at T-Cell!");
        setSize(960, 680);
        setMinimumSize(new Dimension(880, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();

        // Main Container with background.png rendering
        mainContainer = new JPanel(cardLayout) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(COLOR_BG);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        // Create both pages (transparent so the background remains visible)
        JPanel homePage = createHomePage();
        JPanel leaderboardPage = createLeaderboardPage();

        mainContainer.add(homePage, CARD_HOME);
        mainContainer.add(leaderboardPage, CARD_LEADERBOARD);

        add(mainContainer);

        // Display the initial page
        showHomePage();
    }

    /**
     * PAGE 1: HOME / TITLE SCREEN
     * - "Panic at T-Cell!" logo with Minion Attacker above the letter "P"
     * - Sage green PLAY button, khaki gray SETTINGS button, maroon QUIT button
     * - "by r4zz" watermark in the bottom-right corner using HUD font
     */
    private JPanel createHomePage() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2d.setFont(fontHud);

                String credit = "by r4zz";
                int strW = g2d.getFontMetrics().stringWidth(credit);
                int x = getWidth() - strW - 22;
                int y = getHeight() - 18;

                // Subtle drop shadow + main text in HUD font (matching LEADERBOARD)
                g2d.setColor(new Color(15, 8, 10, 210));
                g2d.drawString(credit, x + 1, y + 1);
                g2d.setColor(COLOR_TEXT);
                g2d.drawString(credit, x, y);
                g2d.dispose();
            }
        };
        panel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        // 1. Game Logo: "Panic at T-Cell!" title with Minion Attacker above P
        EmblemLogoComponent logoComponent = new EmblemLogoComponent(minionAttackerImage, "Panic at T-Cell!");

        // 2. Sage Green Button: PLAY
        btnHomePlay = createStyledButton("PLAY", COLOR_SAGE_KUSAM, COLOR_TEXT, 230, 46);

        // 3. Khaki Gray Button: SETTINGS
        btnHomeSettings = createStyledButton("SETTINGS", COLOR_ABU_KHAKI, COLOR_TEXT, 230, 44);

        // 4. Maroon Button: QUIT
        btnHomeQuit = createStyledButton("QUIT", COLOR_MAROON, COLOR_TEXT, 230, 44);

        // Arrange vertically centered
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 24, 0);
        panel.add(logoComponent, gbc);

        gbc.insets = new Insets(6, 0, 6, 0);

        gbc.gridy = 1;
        panel.add(btnHomePlay, gbc);

        gbc.gridy = 2;
        panel.add(btnHomeSettings, gbc);

        gbc.gridy = 3;
        panel.add(btnHomeQuit, gbc);

        return panel;
    }

    /**
     * PAGE 2: LEADERBOARD & USERNAME SCREEN
     */
    private JPanel createLeaderboardPage() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 50, 20, 50));

        // --- TOP SECTION: Game Title & Leaderboard Subtitle (All Centered) ---
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Panic at T-Cell!", SwingConstants.CENTER);
        lblTitle.setFont(fontTitleMedium);
        lblTitle.setForeground(COLOR_KUNING_MENUA);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblLeaderboardHeader = new JLabel("LEADERBOARD", SwingConstants.CENTER);
        lblLeaderboardHeader.setFont(fontHud);
        lblLeaderboardHeader.setForeground(COLOR_TEXT);
        lblLeaderboardHeader.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(lblTitle);
        topPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        topPanel.add(lblLeaderboardHeader);

        panel.add(topPanel, BorderLayout.NORTH);

        // --- CENTER SECTION: Leaderboard Table ---
        String[] columnNames = {"Rank", "Username", "Level", "Total Score", "Firepower"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableLeaderboard = new JTable(tableModel);
        tableLeaderboard.setBackground(COLOR_TABLE_ROW1);
        tableLeaderboard.setForeground(COLOR_TEXT);
        tableLeaderboard.setSelectionBackground(COLOR_SELECTION);
        tableLeaderboard.setSelectionForeground(COLOR_KUNING_MENUA);
        tableLeaderboard.setRowHeight(32);
        tableLeaderboard.setFont(fontNormal);
        tableLeaderboard.setGridColor(COLOR_MAROON);
        tableLeaderboard.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = tableLeaderboard.getTableHeader();
        header.setBackground(COLOR_MAROON);
        header.setForeground(COLOR_TEXT);
        header.setFont(fontNormalBold);
        header.setPreferredSize(new Dimension(0, 34));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setOpaque(true);
                setFont(fontNormal);

                if (!isSelected) {
                    setBackground(row % 2 == 0 ? COLOR_TABLE_ROW1 : COLOR_TABLE_ROW2);
                    setForeground(COLOR_TEXT);
                } else {
                    setBackground(COLOR_SELECTION);
                    setForeground(COLOR_KUNING_MENUA);
                }

                if (column != 1) {
                    setHorizontalAlignment(JLabel.CENTER);
                    setBorder(null);
                } else {
                    setHorizontalAlignment(JLabel.LEFT);
                    setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
                }
                return this;
            }
        };

        for (int i = 0; i < tableLeaderboard.getColumnCount(); i++) {
            tableLeaderboard.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        tableLeaderboard.getColumnModel().getColumn(0).setPreferredWidth(60);
        tableLeaderboard.getColumnModel().getColumn(1).setPreferredWidth(220);
        tableLeaderboard.getColumnModel().getColumn(2).setPreferredWidth(120);
        tableLeaderboard.getColumnModel().getColumn(3).setPreferredWidth(160);
        tableLeaderboard.getColumnModel().getColumn(4).setPreferredWidth(140);

        JScrollPane scrollPane = new JScrollPane(tableLeaderboard);
        scrollPane.getViewport().setBackground(COLOR_TABLE_ROW1);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_MAROON, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        // --- BOTTOM SECTION: "Enter Username : " Input & Action Buttons ---
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 5, 0));

        // Username Input Row
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        inputRow.setOpaque(false);

        JLabel lblEnterUsername = new JLabel("Enter Username : ");
        lblEnterUsername.setFont(fontNormalBold.deriveFont(14f));
        lblEnterUsername.setForeground(COLOR_TEXT);

        tfUsername = new JTextField(18);
        tfUsername.setPreferredSize(new Dimension(230, 36));
        tfUsername.setFont(fontNormalBold.deriveFont(14f));
        tfUsername.setBackground(new Color(0x35, 0x22, 0x27));
        tfUsername.setForeground(COLOR_TEXT);
        tfUsername.setCaretColor(COLOR_KUNING_MENUA);
        tfUsername.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_ABU_KHAKI, 1),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        inputRow.add(lblEnterUsername);
        inputRow.add(tfUsername);

        // Action Button Row (Start Game & Back)
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 10));
        actionRow.setOpaque(false);

        btnStartGame = createStyledButton("START GAME", COLOR_SAGE_KUSAM, COLOR_TEXT, 160, 40);
        btnBackToHome = createStyledButton("BACK", COLOR_MAROON, COLOR_TEXT, 110, 40);

        actionRow.add(btnStartGame);
        actionRow.add(btnBackToHome);

        bottomPanel.add(inputRow);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bottomPanel.add(actionRow);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Helper to create a cleanly styled rectangular button
     */
    private JButton createStyledButton(String text, Color bgColor, Color textColor, int width, int height) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(width, height));
        btn.setMaximumSize(new Dimension(width, height));
        btn.setMinimumSize(new Dimension(width, height));
        btn.setFont(fontNormalBold.deriveFont(14f));
        btn.setBackground(bgColor);
        btn.setForeground(textColor);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        return btn;
    }

    // ==========================================
    // INTEGRATED GAME LOGO EMBLEM COMPONENT
    // ==========================================

    /**
     * EmblemLogoComponent
     * "Panic at T-Cell!" title logo:
     * 1. Title text with dark drop shadow and bottom accent line.
     * 2. Minion Attacker perched right above the letter "P" in "Panic".
     */
    private static class EmblemLogoComponent extends JComponent {
        private final BufferedImage attackerImage;
        private final String titleText;

        public EmblemLogoComponent(BufferedImage attackerImage, String titleText) {
            this.attackerImage = attackerImage;
            this.titleText = titleText;

            setPreferredSize(new Dimension(540, 145));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = getWidth() / 2;

            // 1. Draw Title Text "Panic at T-Cell!"
            g2d.setFont(fontTitleLarge);
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(titleText);
            int textX = cx - (textWidth / 2);
            int textY = 92;

            // Drop Shadow
            g2d.setColor(new Color(15, 8, 10, 220));
            g2d.drawString(titleText, textX + 2, textY + 2);

            // Main Text (Aged Yellow)
            g2d.setColor(COLOR_KUNING_MENUA);
            g2d.drawString(titleText, textX, textY);

            // Simple Bottom Accent Line
            int lineY = textY + 10;
            int lineWidth = Math.max(120, textWidth - 60);
            g2d.setColor(new Color(138, 132, 120, 100));
            g2d.setStroke(new BasicStroke(1.2f));
            g2d.drawLine(cx - lineWidth / 2, lineY, cx + lineWidth / 2, lineY);

            // 2. Draw Minion Attacker right above the letter "P"
            if (attackerImage != null) {
                Graphics2D gAtk = (Graphics2D) g2d.create();
                gAtk.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

                int spriteSize = 48;
                int pCenterX = textX + (fm.charWidth('P') / 2);
                int pTopY = textY - fm.getAscent() - (spriteSize / 2) + 4;

                gAtk.rotate(Math.toRadians(-12), pCenterX, pTopY);
                gAtk.drawImage(attackerImage, pCenterX - spriteSize / 2, pTopY - spriteSize / 2, spriteSize, spriteSize, null);
                gAtk.dispose();
            }

            g2d.dispose();
        }
    }

    // ==========================================
    // PAGE NAVIGATION METHODS (CARDLAYOUT)
    // ==========================================

    public void showHomePage() {
        cardLayout.show(mainContainer, CARD_HOME);
    }

    public void showLeaderboardPage() {
        cardLayout.show(mainContainer, CARD_LEADERBOARD);
    }

    // ==========================================
    // PRESENTER ACCESS METHODS (MVP)
    // ==========================================

    public String getUsernameInput() {
        return tfUsername.getText().trim();
    }

    public void setUsernameInput(String username) {
        tfUsername.setText(username);
    }

    public JTable getTableLeaderboard() {
        return tableLeaderboard;
    }

    public void setTableData(List<Object[]> rows) {
        tableModel.setRowCount(0);
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    // Page 1 Listeners: Home
    public void addHomePlayListener(ActionListener listener) {
        btnHomePlay.addActionListener(listener);
    }

    public void addHomeSettingsListener(ActionListener listener) {
        btnHomeSettings.addActionListener(listener);
    }

    public void addHomeQuitListener(ActionListener listener) {
        btnHomeQuit.addActionListener(listener);
    }

    // Page 2 Listeners: Leaderboard
    public void addStartGameListener(ActionListener listener) {
        btnStartGame.addActionListener(listener);
    }

    public void addBackToHomeListener(ActionListener listener) {
        btnBackToHome.addActionListener(listener);
    }

    public void addTableMouseListener(MouseAdapter adapter) {
        tableLeaderboard.addMouseListener(adapter);
    }

    public void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public void showMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
