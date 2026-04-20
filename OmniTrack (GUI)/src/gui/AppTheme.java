package gui;

import java.awt.*;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

// ============================================================
// CONCEPT: UTILITY / CONSTANTS CLASS
// AppTheme centralizes ALL visual constants (colors, fonts, sizes)
// in one place. Every panel imports this class to stay consistent.
//
// WHY DO THIS?
// If you ever want to change the app's accent color from blue to
// green, you change it in ONE place here — not in 8 different files.
// This is the DRY principle: "Don't Repeat Yourself."
//
// All fields are 'public static final' — they belong to the class
// (static), cannot be changed (final), and are accessible anywhere (public).
// ============================================================
public class AppTheme {

    // ---- SIDEBAR COLORS ----
    // Color(r, g, b) constructor — red, green, blue values 0–255
    public static final Color SIDEBAR_BG    = new Color(18,  24,  38);   // Very dark navy
    public static final Color SIDEBAR_BTN   = new Color(30,  39,  60);   // Slightly lighter navy
    public static final Color ACCENT        = new Color(58,  134, 255);  // Bright blue (hover/selected)
    public static final Color ACCENT_DARK   = new Color(38,  100, 200);  // Darker blue (logo bar)

    // ---- CONTENT AREA COLORS ----
    public static final Color CONTENT_BG    = new Color(240, 243, 250);  // Off-white
    public static final Color CARD_BG       = Color.WHITE;
    public static final Color HEADER_BG     = new Color(44,  62,  80);   // Dark slate header

    // ---- TEXT COLORS ----
    public static final Color TEXT_LIGHT    = new Color(236, 240, 241);  // Near white
    public static final Color TEXT_DARK     = new Color(33,  44,  57);   // Near black
    public static final Color TEXT_MUTED    = new Color(150, 165, 180);  // Gray

    // ---- STATUS COLORS (for JTable status column) ----
    public static final Color STATUS_PENDING   = new Color(255, 165,  0);  // Orange
    public static final Color STATUS_TRANSIT   = new Color(58,  134, 255); // Blue
    public static final Color STATUS_DELIVERED = new Color(39,  174,  96); // Green

    // ---- TABLE COLORS ----
    public static final Color TABLE_EVEN_ROW = Color.WHITE;
    public static final Color TABLE_ODD_ROW  = new Color(235, 242, 255);  // Light blue stripe
    public static final Color TABLE_HEADER   = new Color(44,   62,  80);  // Dark header

    // ---- BOTTOM STATUS BAR ----
    public static final Color STATUS_BAR_BG  = new Color(30,  39,  60);

    // ============================================================
    // FONTS — Using "Segoe UI" (Windows), then "SansSerif" as fallback
    // new Font(name, style, size)
    // style: Font.PLAIN, Font.BOLD, Font.ITALIC
    // ============================================================
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_PANEL_HEAD = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_LABEL      = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO       = new Font("Consolas",  Font.PLAIN, 13);
    public static final Font FONT_NAV_BTN    = new Font("Segoe UI", Font.BOLD,  13);

    // ---- WINDOW & LAYOUT DIMENSIONS ----
    public static final int SIDEBAR_WIDTH  = 210;
    public static final int WINDOW_WIDTH   = 1150;
    public static final int WINDOW_HEIGHT  = 720;

    // ============================================================
    // HELPER METHODS
    // Static factory methods that create commonly reused UI objects.
    // ============================================================

    // Creates a card-style border (thin line + inner padding)
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 225), 1),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        );
    }

    // Creates a panel header bar (colored background with title label)
    public static javax.swing.JPanel createPanelHeader(String title) {
        javax.swing.JPanel header = new javax.swing.JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
        header.setBackground(HEADER_BG);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        javax.swing.JLabel lbl = new javax.swing.JLabel(title);
        lbl.setFont(FONT_PANEL_HEAD);
        lbl.setForeground(TEXT_LIGHT);
        header.add(lbl);
        return header;
    }

    // Creates a styled accent button (blue background)
    public static javax.swing.JButton accentButton(String text) {
        javax.swing.JButton btn = new javax.swing.JButton(text);
        btn.setFont(FONT_LABEL);
        btn.setBackground(ACCENT);
        btn.setForeground(TEXT_LIGHT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 38));
        return btn;
    }

    // Creates a styled form input field
    public static javax.swing.JTextField inputField() {
        javax.swing.JTextField field = new javax.swing.JTextField();
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 200, 215), 1, true),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        field.setPreferredSize(new Dimension(250, 32));
        return field;
    }
}
