package client.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.event.MouseInputAdapter;

/**
 * Centralizes the light, minimalist visual theme of the GUI: color palette,
 * fonts and styled component factories.
 */
public final class UITheme {

    // Background palette (light)
    public static final Color BG_DARK = new Color(0xFF, 0xFF, 0xFF);
    public static final Color BG_PANEL = new Color(0xF7, 0xF7, 0xFA);
    public static final Color BG_ELEVATED = new Color(0xEE, 0xED, 0xF5);

    // Purple accent (unchanged)
    public static final Color ACCENT = new Color(0x7F, 0x77, 0xDD);
    public static final Color ACCENT_HOVER = new Color(0x6B, 0x5F, 0xC8);
    public static final Color ACCENT_DARK = new Color(0xAF, 0xA9, 0xEC);

    // Text
    public static final Color TEXT_PRIMARY = new Color(0x1F, 0x1F, 0x24);
    public static final Color TEXT_SECONDARY = new Color(0x70, 0x70, 0x7C);

    // Status colors
    public static final Color SUCCESS = new Color(0x1D, 0x9E, 0x75);
    public static final Color ERROR = new Color(0xD8, 0x4B, 0x4B);
    public static final Color BORDER = new Color(0xDD, 0xDD, 0xE4);

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private UITheme() {
    }

    /**
     * Creates a flat, modern button with hover effect.
     *
     * @param text button label
     * @param primary if true uses the accent color, otherwise a subtle panel
     * @return the styled button
     */
    public static JButton button(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        final Color base = primary ? ACCENT : BG_ELEVATED;
        final Color hover = primary ? ACCENT_HOVER : BORDER;
        final Color fg = primary ? Color.WHITE : TEXT_PRIMARY;

        btn.setBackground(base);
        btn.setForeground(fg);
        btn.setOpaque(true);

        btn.addMouseListener(new MouseInputAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(hover);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(base);
            }
        });

        return btn;
    }
}
