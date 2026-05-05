package gui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

// ============================================================
// AppTheme — Shared constants for fonts and layout sizes.
// NO custom colors or CSS. All panels use JavaFX default
// Modena styling. Only fonts and dimensions are defined here.
// ============================================================
public class AppTheme {

    // ---- FONTS ----
    public static final Font FONT_TITLE      = Font.font("Segoe UI", FontWeight.BOLD,   22);
    public static final Font FONT_SUBTITLE   = Font.font("Segoe UI", FontWeight.NORMAL, 12);
    public static final Font FONT_PANEL_HEAD = Font.font("Segoe UI", FontWeight.BOLD,   15);
    public static final Font FONT_BODY       = Font.font("Segoe UI", FontWeight.NORMAL, 13);
    public static final Font FONT_LABEL      = Font.font("Segoe UI", FontWeight.BOLD,   12);
    public static final Font FONT_SMALL      = Font.font("Segoe UI", FontWeight.NORMAL, 11);
    public static final Font FONT_MONO       = Font.font("Consolas",  FontWeight.NORMAL, 13);
    public static final Font FONT_NAV_BTN    = Font.font("Segoe UI", FontWeight.BOLD,   13);

    // ---- WINDOW & LAYOUT DIMENSIONS ----
    public static final int SIDEBAR_WIDTH = 210;
    public static final int WINDOW_WIDTH  = 1100;
    public static final int WINDOW_HEIGHT = 680;

    // Creates a bold section header label (no background color)
    public static Label createPanelHeader(String title) {
        Label lbl = new Label(title);
        lbl.setFont(FONT_PANEL_HEAD);
        lbl.setPadding(new Insets(12, 20, 8, 16));
        return lbl;
    }

    // Creates a standard button (uses JavaFX default styling)
    public static Button accentButton(String text) {
        Button btn = new Button(text);
        btn.setFont(FONT_LABEL);
        btn.setPrefSize(160, 36);
        return btn;
    }

    // Creates a standard input field
    public static TextField inputField() {
        TextField field = new TextField();
        field.setFont(FONT_BODY);
        field.setPrefSize(250, 32);
        return field;
    }
}
