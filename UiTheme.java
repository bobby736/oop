package Main;

// UiTheme.java
// Centralized UI theme, helper factory methods and look-and-feel hints.
// Replace the existing UiTheme.java with this updated version.
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.BorderUIResource;
import java.awt.*;

/**
 * Centralized UI theme and small helper factory methods used across the app. -
 * Palette uses #36F99F (PRIMARY) and #27DE8A (ACCENT) - Provides helper methods
 * to style buttons, create headers, and apply L&F hints. - Keep this file in
 * the Main package to match other project sources.
 */
public class UiTheme {

    // Fonts
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font HERO_FONT = new Font(FONT_FAMILY, Font.BOLD, 30);
    public static final Font HEADER_FONT = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font NORMAL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font SMALL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 11);

    // Colors (requested palette)
    public static final Color PRIMARY = new Color(0x36, 0xF9, 0x9F); // #36F99F
    public static final Color ACCENT = new Color(0x27, 0xDE, 0x8A); // #27DE8A
    public static final Color HEADER_TEXT = Color.WHITE;
    public static final Color BG = new Color(250, 250, 250);
    public static final Color PANEL_BG = Color.WHITE;
    public static final Color TEXT_COLOR = new Color(48, 48, 48);
    public static final Color MUTED = new Color(140, 140, 140);
    public static final Color BORDER_COLOR = new Color(220, 220, 220);

    // Graph palette
    public static final Color[] GRAPH_COLORS = new Color[]{
        PRIMARY,
        ACCENT,
        new Color(156, 39, 176)
    };

    // Sizes
    public static final int HEADER_HEIGHT = 62;
    public static final int SIDE_WIDTH = 260;
    public static final int CONTROL_HEIGHT = 34;
    public static final int ICON_SIZE = 20;

    // Logo path (splash and headers)
    public static final String LOGO_PATH = "data/logo.png";

    // Light convenience Insets
    public static final EmptyBorder PANEL_PADDING = new EmptyBorder(12, 12, 12, 12);

    /**
     * Apply a few UIManager hints for consistent look & feel. If FlatLaf is
     * present and set, these still help tune colors.
     */
    public static void applyLookAndFeelHints() {
        try {
            UIManager.put("Button.font", NORMAL_FONT);
            UIManager.put("Label.font", NORMAL_FONT);
            UIManager.put("TextField.font", NORMAL_FONT);
            UIManager.put("TextArea.font", NORMAL_FONT);
            UIManager.put("ComboBox.font", NORMAL_FONT);
            UIManager.put("ToggleButton.font", NORMAL_FONT);
            UIManager.put("Table.font", NORMAL_FONT);
            UIManager.put("Table.rowHeight", 26);
            UIManager.put("Table.selectionBackground", ACCENT.darker());
            UIManager.put("Table.selectionForeground", HEADER_TEXT);
            UIManager.put("Panel.background", BG);
            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("TextField.border", new BorderUIResource.LineBorderUIResource(BORDER_COLOR));
            UIManager.put("TextArea.border", new BorderUIResource.LineBorderUIResource(BORDER_COLOR));
            UIManager.put("ScrollPane.border", new BorderUIResource.LineBorderUIResource(BORDER_COLOR));
        } catch (Exception ignore) {
        }
    }

    /**
     * Style a JButton to match the app's pill-shaped primary button look. Call
     * this after creating the JButton.
     */
    public static void stylePrimaryButton(JButton b) {
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFont(NORMAL_FONT.deriveFont(Font.BOLD));
        b.setFocusPainted(false);
        b.setBorder(createPillBorder(PRIMARY.darker()));
        b.setPreferredSize(new Dimension(120, CONTROL_HEIGHT));
        b.setOpaque(true);
    }

    /**
     * Style a secondary (outline) button.
     */
    public static void styleOutlineButton(JButton b) {
        b.setBackground(PANEL_BG);
        b.setForeground(PRIMARY.darker());
        b.setFont(NORMAL_FONT);
        b.setFocusPainted(false);
        b.setBorder(createPillBorder(BORDER_COLOR));
        b.setPreferredSize(new Dimension(120, CONTROL_HEIGHT));
        b.setOpaque(true);
    }

    /**
     * Create a pill-shaped border with given color.
     */
    public static Border createPillBorder(Color c) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(c, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        );
    }

    /**
     * Create a header panel with a left title and optional right components
     * (e.g., user menu). The header is drawn with a subtle horizontal gradient
     * between PRIMARY -> ACCENT.
     */
    public static JPanel createHeaderPanel(String titleText, JComponent rightComponent) {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY, w, 0, ACCENT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, HEADER_HEIGHT));

        // Left: logo + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        left.setOpaque(false);
        JLabel lblTitle = new JLabel(titleText);
        lblTitle.setFont(HEADER_FONT);
        lblTitle.setForeground(HEADER_TEXT);

        // optional logo if exists
        try {
            java.io.File logo = new java.io.File(LOGO_PATH);
            if (logo.exists()) {
                ImageIcon ic = new ImageIcon(logo.getAbsolutePath());
                Image scaled = ic.getImage().getScaledInstance(36, 36, Image.SCALE_SMOOTH);
                JLabel logoLbl = new JLabel(new ImageIcon(scaled));
                left.add(logoLbl);
            }
        } catch (Exception ignore) {
        }

        left.add(lblTitle);
        header.add(left, BorderLayout.WEST);

        // Right: user label or controls
        if (rightComponent != null) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
            right.setOpaque(false);
            right.add(rightComponent);
            header.add(right, BorderLayout.EAST);
        }

        return header;
    }

    /**
     * Create a search JTextField with consistent styling.
     */
    public static JTextField createSearchField(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(NORMAL_FONT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return f;
    }

    /**
     * Helper: create a small circular avatar placeholder (used in header).
     */
    public static JLabel createAvatarPlaceholder(int size) {
        JLabel lbl = new JLabel();
        lbl.setPreferredSize(new Dimension(size, size));
        lbl.setOpaque(true);
        lbl.setBackground(Color.WHITE);
        lbl.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 120)));
        return lbl;
    }
}
