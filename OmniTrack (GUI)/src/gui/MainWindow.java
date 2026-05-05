package gui;

import services.LogisticsManager;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.application.Platform;

// ============================================================
// CONCEPT: MainWindow creates the main JavaFX scene
// We create a Stage with a Scene containing a BorderPane.
// We get all window functionality (title bar, minimize/close buttons, resize) for free.
// We only override/add the things specific to OmniTrack.
//
// CONCEPT: ENCAPSULATION -- private fields for all child panels
// and the shared LogisticsManager reference. External code only
// calls showCard() and updateStatus().
// ============================================================
public class MainWindow {

    // CONCEPT: ENCAPSULATION -- all fields are private
    private final LogisticsManager manager;
    private BorderPane root;       // Main layout: left sidebar, center content, bottom status
    private StackPane contentArea; // The right-side content region for switching panels
    private Label statusLabel;     // Bottom status bar message
    private Label countLabel;      // Bottom shipment count

    // CONCEPT: STATIC FINAL STRINGS -- constants for panel names
    // Using constants prevents typos (e.g., "VIW" vs "VIEW")
    public static final String CARD_VIEW   = "VIEW";
    public static final String CARD_ADD    = "ADD";
    public static final String CARD_SEARCH = "SEARCH";
    public static final String CARD_UPDATE = "UPDATE";
    public static final String CARD_REPORT = "REPORT";

    // Panel references -- kept so we can call refresh() on them
    private ViewShipmentsPanel viewPanel;
    private AddShipmentPanel   addPanel;
    private SearchPanel        searchPanel;
    private UpdateStatusPanel  updatePanel;
    private ReportPanel        reportPanel;

    // ============================================================
    // CONCEPT: CONSTRUCTOR -- sets up the entire window
    // ============================================================
    public MainWindow() {
        // CONCEPT: OBJECT CREATION of service layer
        // LogisticsManager constructor loads logistics.dat automatically
        manager = new LogisticsManager();

        // Build the main layout
        root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(buildContentArea());
        root.setBottom(buildStatusBar());
        root.setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));

        // Show the View All panel by default when window opens
        showCard(CARD_VIEW);
        updateStatus("Welcome to OmniTrack! Data loaded from logistics.dat");
    }

    public void show(Stage stage) {
        Scene scene = new Scene(root, AppTheme.WINDOW_WIDTH, AppTheme.WINDOW_HEIGHT);
        stage.setTitle("OmniTrack: Logistics Tracker  v1.0");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);

        // Handle close event
        stage.setOnCloseRequest(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Exit OmniTrack");
            alert.setHeaderText("Save all shipment data before closing?");
            alert.setContentText("Choose your option.");

            ButtonType saveButton = new ButtonType("Save and Exit");
            ButtonType exitButton = new ButtonType("Exit without Saving");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(saveButton, exitButton, cancelButton);

            alert.showAndWait().ifPresent(response -> {
                if (response == saveButton) {
                    manager.saveToFile();
                    Platform.exit();
                } else if (response == exitButton) {
                    Platform.exit();
                } else {
                    e.consume(); // Cancel the close
                }
            });
        });

        stage.show();
    }

    // ============================================================
    // METHOD: buildSidebar
    // Creates the dark left sidebar with the logo and nav buttons.
    //
    // CONCEPT: VBox -- stacks components top-to-bottom
    // Region for spacing, VBox.setVgrow for expanding space
    // ============================================================
    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.setBackground(new Background(new BackgroundFill(AppTheme.SIDEBAR_BG, null, null)));
        sidebar.setPrefWidth(AppTheme.SIDEBAR_WIDTH);
        sidebar.setSpacing(12);
        sidebar.setPadding(new Insets(12, 0, 12, 0));

        // --- Logo panel at top of sidebar ---
        VBox logoArea = new VBox();
        logoArea.setBackground(new Background(new BackgroundFill(AppTheme.ACCENT_DARK, null, null)));
        logoArea.setPrefSize(AppTheme.SIDEBAR_WIDTH, 90);
        logoArea.setPadding(new Insets(14, 16, 10, 16));
        logoArea.setAlignment(javafx.geometry.Pos.CENTER);

        Label title = new Label("OmniTrack");
        title.setFont(AppTheme.FONT_TITLE);
        title.setTextFill(AppTheme.TEXT_LIGHT);

        Label subtitle = new Label("Logistics Tracker");
        subtitle.setFont(AppTheme.FONT_SUBTITLE);
        subtitle.setTextFill(AppTheme.TEXT_MUTED);

        logoArea.getChildren().addAll(title, subtitle);

        // --- Nav buttons (each calls showCard with a card name) ---
        Button btnView   = makeNavBtn("  = View All Shipments",   CARD_VIEW);
        Button btnAdd    = makeNavBtn("  + Add New Shipment",      CARD_ADD);
        Button btnSearch = makeNavBtn("  ? Search by ID",          CARD_SEARCH);
        Button btnUpdate = makeNavBtn("  ~ Update Status",         CARD_UPDATE);
        Button btnReport = makeNavBtn("  % Summary Report",        CARD_REPORT);

        // --- Save button pinned to the bottom via Region ---
        Button btnSave = makeNavBtn("  [S] Save Data Now", null);
        btnSave.setOnAction(e -> {
            manager.saveToFile();
            updateStatus("Data saved to logistics.dat successfully.");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Saved");
            alert.setHeaderText("All " + manager.getShipmentCount() + " shipment(s) saved.");
            alert.showAndWait();
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(logoArea, btnView, btnAdd, btnSearch, btnUpdate, btnReport, spacer, btnSave);

        return sidebar;
    }

    // ============================================================
    // METHOD: buildContentArea
    // Creates the right-side panel with StackPane for switching panels.
    //
    // CONCEPT: StackPane -- shows ONE panel at a time from a stack.
    // We control visibility by setting visible property.
    // ============================================================
    private StackPane buildContentArea() {
        contentArea = new StackPane();
        contentArea.setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));

        // CONCEPT: OBJECT CREATION -- each panel gets manager reference
        viewPanel   = new ViewShipmentsPanel(manager, this);
        addPanel    = new AddShipmentPanel(manager, this);
        searchPanel = new SearchPanel(manager);
        updatePanel = new UpdateStatusPanel(manager, this);
        reportPanel = new ReportPanel(manager);

        // Add each panel to StackPane (cast as Nodes)
        contentArea.getChildren().addAll((javafx.scene.Node)viewPanel, (javafx.scene.Node)addPanel, (javafx.scene.Node)searchPanel, (javafx.scene.Node)updatePanel, (javafx.scene.Node)reportPanel);

        return contentArea;
    }

    // ============================================================
    // METHOD: buildStatusBar
    // Creates the thin dark bar at the very bottom of the window.
    // ============================================================
    private HBox buildStatusBar() {
        HBox bar = new HBox();
        bar.setBackground(new Background(new BackgroundFill(AppTheme.STATUS_BAR_BG, null, null)));
        bar.setPrefHeight(28);
        bar.setPadding(new Insets(0, 14, 0, 14));

        statusLabel = new Label("Initializing...");
        statusLabel.setFont(AppTheme.FONT_SMALL);
        statusLabel.setTextFill(AppTheme.TEXT_LIGHT);

        countLabel = new Label("OmniTrack v1.0");
        countLabel.setFont(AppTheme.FONT_SMALL);
        countLabel.setTextFill(AppTheme.TEXT_MUTED);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(statusLabel, spacer, countLabel);
        return bar;
    }

    // ============================================================
    // PUBLIC METHODS -- called by child panels to trigger actions
    // ============================================================

    // Switches the visible panel in the StackPane content area
    public void showCard(String cardName) {
        // Hide all panels
        contentArea.getChildren().forEach(node -> node.setVisible(false));
        // Show the target panel
        switch (cardName) {
            case CARD_VIEW:   viewPanel.setVisible(true); viewPanel.refresh(); break;
            case CARD_ADD:    addPanel.setVisible(true); break;
            case CARD_SEARCH: searchPanel.setVisible(true); break;
            case CARD_UPDATE: updatePanel.setVisible(true); break;
            case CARD_REPORT: reportPanel.setVisible(true); reportPanel.refresh(); break;
        }
    }

    // Updates the bottom status bar message
    public void updateStatus(String message) {
        statusLabel.setText(message);
        countLabel.setText("Total Shipments: " + manager.getShipmentCount() + "  |  v1.0");
    }

    public BorderPane getRoot() {
        return root;
    }

    // ============================================================
    // PRIVATE HELPER: makeNavBtn
    // Creates a consistently styled sidebar navigation button.
    //
    // CONCEPT: Event handlers for hover effect
    // ============================================================
    private Button makeNavBtn(String label, String cardName) {
        Button btn = new Button(label);
        btn.setFont(AppTheme.FONT_NAV_BTN);
        btn.setTextFill(AppTheme.TEXT_LIGHT);
        btn.setStyle("-fx-background-color: rgb(30,39,60); -fx-border-color: transparent; -fx-cursor: hand;");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(48);
        btn.setPadding(new Insets(0, 8, 0, 16));
        btn.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        // Hover effect
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: rgb(58,134,255); -fx-border-color: transparent; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: rgb(30,39,60); -fx-border-color: transparent; -fx-cursor: hand;"));

        // Action
        if (cardName != null) {
            btn.setOnAction(e -> showCard(cardName));
        }

        return btn;
    }
}
