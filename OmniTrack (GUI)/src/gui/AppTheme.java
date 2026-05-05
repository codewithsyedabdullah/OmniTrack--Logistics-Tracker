package gui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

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
    // Color.rgb(r, g, b) constructor — red, green, blue values 0–255
    public static final Color SIDEBAR_BG    = Color.rgb(18,  24,  38);   // Very dark navy
    public static final Color SIDEBAR_BTN   = Color.rgb(30,  39,  60);   // Slightly lighter navy
    public static final Color ACCENT        = Color.rgb(58,  134, 255);  // Bright blue (hover/selected)
    public static final Color ACCENT_DARK   = Color.rgb(38,  100, 200);  // Darker blue (logo bar)

    // ---- CONTENT AREA COLORS ----
    public static final Color CONTENT_BG    = Color.rgb(240, 243, 250);  // Off-white
    public static final Color CARD_BG       = Color.WHITE;
    public static final Color HEADER_BG     = Color.rgb(44,  62,  80);   // Dark slate header

    // ---- TEXT COLORS ----
    public static final Color TEXT_LIGHT    = Color.rgb(236, 240, 241);  // Near white
    public static final Color TEXT_DARK     = Color.rgb(33,  44,  57);   // Near black
    public static final Color TEXT_MUTED    = Color.rgb(150, 165, 180);  // Gray

    // ---- STATUS COLORS (for TableView status column) ----
    public static final Color STATUS_PENDING   = Color.rgb(255, 165,  0);  // Orange
    public static final Color STATUS_TRANSIT   = Color.rgb(58,  134, 255); // Blue
    public static final Color STATUS_DELIVERED = Color.rgb(39,  174,  96); // Green

    // ---- TABLE COLORS ----
    public static final Color TABLE_EVEN_ROW = Color.WHITE;
    public static final Color TABLE_ODD_ROW  = Color.rgb(235, 242, 255);  // Light blue stripe
    public static final Color TABLE_HEADER   = Color.rgb(44,   62,  80);  // Dark header

    // ---- BOTTOM STATUS BAR ----
    public static final Color STATUS_BAR_BG  = Color.rgb(30,  39,  60);

    // ============================================================
    // FONTS — Using "Segoe UI" (Windows), then "SansSerif" as fallback
    // Font.font(family, weight, size)
    // ============================================================
    public static final Font FONT_TITLE      = Font.font("Segoe UI", FontWeight.BOLD, 22);
    public static final Font FONT_SUBTITLE   = Font.font("Segoe UI", FontWeight.NORMAL, 12);
    public static final Font FONT_PANEL_HEAD = Font.font("Segoe UI", FontWeight.BOLD, 16);
    public static final Font FONT_BODY       = Font.font("Segoe UI", FontWeight.NORMAL, 13);
    public static final Font FONT_LABEL      = Font.font("Segoe UI", FontWeight.BOLD, 12);
    public static final Font FONT_SMALL      = Font.font("Segoe UI", FontWeight.NORMAL, 11);
    public static final Font FONT_MONO       = Font.font("Consolas", FontWeight.NORMAL, 13);
    public static final Font FONT_NAV_BTN    = Font.font("Segoe UI", FontWeight.BOLD, 13);

    // ---- WINDOW & LAYOUT DIMENSIONS ----
    public static final int SIDEBAR_WIDTH  = 260;
    public static final int WINDOW_WIDTH   = 1150;
    public static final int WINDOW_HEIGHT  = 720;

    // ============================================================
    // HELPER METHODS
    // Static factory methods that create commonly reused UI objects.
    // ============================================================

    // Creates a card-style border (thin line + inner padding)
    public static Border cardBorder() {
        return new Border(new BorderStroke(Color.rgb(210, 215, 225), BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT));
    }

    // Creates a panel header bar (colored background with title label)
    public static HBox createPanelHeader(String title) {
        HBox header = new HBox();
        header.setBackground(new Background(new BackgroundFill(HEADER_BG, CornerRadii.EMPTY, Insets.EMPTY)));
        header.setPadding(new Insets(14, 20, 14, 20));
        Label lbl = new Label(title);
        lbl.setFont(FONT_PANEL_HEAD);
        lbl.setTextFill(TEXT_LIGHT);
        header.getChildren().add(lbl);
        return header;
    }

    // Creates a styled accent button (blue background)
    public static Button accentButton(String text) {
        Button btn = new Button(text);
        btn.setFont(FONT_LABEL);
        btn.setStyle("-fx-background-color: rgb(58,134,255); -fx-text-fill: rgb(236,240,241); -fx-border-color: transparent; -fx-cursor: hand;");
        btn.setPrefSize(160, 38);
        return btn;
    }

    // Creates a styled form input field
    public static TextField inputField() {
        TextField field = new TextField();
        field.setFont(FONT_BODY);
        field.setStyle("-fx-border-color: rgb(190,200,215); -fx-border-radius: 3; -fx-background-radius: 3;");
        field.setPrefSize(250, 32);
        field.setPadding(new Insets(5, 8, 5, 8));
        return field;
    }
}
