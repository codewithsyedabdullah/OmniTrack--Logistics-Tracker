package gui;

import services.LogisticsManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.application.Platform;

// ============================================================
// MainWindow — builds the main JavaFX scene.
// Pure JavaFX default (Modena) styling — no custom CSS.
// Layout: BorderPane → left=sidebar, center=content, bottom=statusbar
// ============================================================
public class MainWindow {

    private final LogisticsManager manager;
    private BorderPane root;
    private StackPane  contentArea;
    private Label      statusLabel;
    private Label      countLabel;

    public static final String CARD_VIEW   = "VIEW";
    public static final String CARD_ADD    = "ADD";
    public static final String CARD_SEARCH = "SEARCH";
    public static final String CARD_UPDATE = "UPDATE";
    public static final String CARD_REPORT = "REPORT";

    private ViewShipmentsPanel viewPanel;
    private AddShipmentPanel   addPanel;
    private SearchPanel        searchPanel;
    private UpdateStatusPanel  updatePanel;
    private ReportPanel        reportPanel;

    public MainWindow() {
        manager = new LogisticsManager();

        root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(buildContentArea());
        root.setBottom(buildStatusBar());

        showCard(CARD_VIEW);
        updateStatus("Welcome to OmniTrack! Data loaded from " + "logistics.xls");
    }

    public void show(Stage stage) {
        Scene scene = new Scene(root, AppTheme.WINDOW_WIDTH, AppTheme.WINDOW_HEIGHT);
        stage.setTitle("OmniTrack: Logistics Tracker  v1.0");
        stage.setMinWidth(880);
        stage.setMinHeight(580);
        stage.setScene(scene);

        stage.setOnCloseRequest(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Exit OmniTrack");
            alert.setHeaderText("Save data before closing?");
            ButtonType saveBtn   = new ButtonType("Save and Exit");
            ButtonType noSaveBtn = new ButtonType("Exit without Saving");
            ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(saveBtn, noSaveBtn, cancelBtn);
            alert.showAndWait().ifPresent(resp -> {
                if (resp == saveBtn)   { manager.saveToFile(); Platform.exit(); }
                else if (resp == noSaveBtn) { Platform.exit(); }
                else                        { e.consume(); }
            });
        });

        stage.show();
    }

    // ---- SIDEBAR ----
    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(AppTheme.SIDEBAR_WIDTH);
        sidebar.setSpacing(4);
        sidebar.setPadding(new Insets(12, 8, 12, 8));

        Label title = new Label("OmniTrack");
        title.setFont(AppTheme.FONT_TITLE);
        Label subtitle = new Label("Logistics Tracker");
        subtitle.setFont(AppTheme.FONT_SUBTITLE);

        VBox logoArea = new VBox(2, title, subtitle);
        logoArea.setAlignment(Pos.CENTER);
        logoArea.setPadding(new Insets(14, 0, 14, 0));

        Button btnView   = makeNavBtn("View All Shipments",   CARD_VIEW);
        Button btnAdd    = makeNavBtn("Add New Shipment",     CARD_ADD);
        Button btnSearch = makeNavBtn("Search by ID",         CARD_SEARCH);
        Button btnUpdate = makeNavBtn("Update Status",        CARD_UPDATE);
        Button btnReport = makeNavBtn("Summary Report",       CARD_REPORT);

        Button btnSave = makeNavBtn("Save Data Now", null);
        btnSave.setOnAction(e -> {
            manager.saveToFile();
            updateStatus("Data saved to logistics.xls successfully.");
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Saved");
            a.setHeaderText("Saved " + manager.getShipmentCount() + " shipment(s) to logistics.xls");
            a.showAndWait();
        });

        Separator sep = new Separator();
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(logoArea, sep,
                btnView, btnAdd, btnSearch, btnUpdate, btnReport,
                spacer, btnSave);
        return sidebar;
    }

    // ---- CONTENT AREA ----
    private StackPane buildContentArea() {
        contentArea = new StackPane();

        viewPanel   = new ViewShipmentsPanel(manager, this);
        addPanel    = new AddShipmentPanel(manager, this);
        searchPanel = new SearchPanel(manager);
        updatePanel = new UpdateStatusPanel(manager, this);
        reportPanel = new ReportPanel(manager);

        contentArea.getChildren().addAll(
                (javafx.scene.Node) viewPanel,
                (javafx.scene.Node) addPanel,
                (javafx.scene.Node) searchPanel,
                (javafx.scene.Node) updatePanel,
                (javafx.scene.Node) reportPanel);
        return contentArea;
    }

    // ---- STATUS BAR ----
    private HBox buildStatusBar() {
        HBox bar = new HBox();
        bar.setPadding(new Insets(4, 14, 4, 14));
        bar.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1 0 0 0;");

        statusLabel = new Label("Initializing...");
        statusLabel.setFont(AppTheme.FONT_SMALL);

        countLabel = new Label("OmniTrack v1.0");
        countLabel.setFont(AppTheme.FONT_SMALL);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        bar.getChildren().addAll(statusLabel, spacer, countLabel);
        return bar;
    }

    // ---- PUBLIC METHODS ----
    public void showCard(String cardName) {
        contentArea.getChildren().forEach(node -> node.setVisible(false));
        switch (cardName) {
            case CARD_VIEW:   viewPanel.setVisible(true);   viewPanel.refresh();   break;
            case CARD_ADD:    addPanel.setVisible(true);                            break;
            case CARD_SEARCH: searchPanel.setVisible(true);                         break;
            case CARD_UPDATE: updatePanel.setVisible(true);                         break;
            case CARD_REPORT: reportPanel.setVisible(true); reportPanel.refresh();  break;
        }
    }

    public void updateStatus(String message) {
        statusLabel.setText(message);
        countLabel.setText("Shipments: " + manager.getShipmentCount() + "  |  v1.0");
    }

    public BorderPane getRoot() { return root; }

    private Button makeNavBtn(String label, String cardName) {
        Button btn = new Button(label);
        btn.setFont(AppTheme.FONT_NAV_BTN);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(42);
        btn.setAlignment(Pos.CENTER_LEFT);
        if (cardName != null) btn.setOnAction(e -> showCard(cardName));
        return btn;
    }
}
