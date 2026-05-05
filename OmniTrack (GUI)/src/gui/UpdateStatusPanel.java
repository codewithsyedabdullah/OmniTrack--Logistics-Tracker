package gui;

import services.LogisticsManager;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

// ============================================================
// CONCEPT: INHERITANCE -- UpdateStatusPanel EXTENDS VBox
//
// Demonstrates:
//   - ComboBox (dropdown) for selecting from fixed options
//   - boolean RETURN TYPE from updateShipmentStatus()
//   - Setter method (setStatus) respecting Encapsulation
//   - Dynamic UI feedback (colored result label)
// ============================================================
public class UpdateStatusPanel extends VBox {

    private final LogisticsManager manager;
    private final MainWindow       mainWindow;

    private TextField    txtId;
    private ComboBox<String> cboStatus;
    private Label        lblResult;

    // CONCEPT: STATIC FINAL -- the valid status options
    private static final String[] STATUS_OPTIONS = {"Pending", "In Transit", "Delivered"};

    public UpdateStatusPanel(LogisticsManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setSpacing(10);
        setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));
        setPadding(new Insets(10));

        getChildren().addAll(AppTheme.createPanelHeader("  Update Shipment Status"), buildBody());
    }

    private VBox buildBody() {
        VBox body = new VBox(10);
        body.setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));
        body.setPadding(new Insets(30, 60, 20, 60));

        // ---- Card ----
        GridPane card = new GridPane();
        card.setBackground(new Background(new BackgroundFill(AppTheme.CARD_BG, null, null)));
        card.setBorder(AppTheme.cardBorder());
        card.setHgap(10);
        card.setVgap(10);
        card.setPadding(new Insets(10));

        // --- Row 0: Tracking ID ---
        Label lblId = new Label("Tracking ID:");
        lblId.setFont(AppTheme.FONT_LABEL);
        lblId.setTextFill(AppTheme.TEXT_DARK);

        txtId = AppTheme.inputField();
        txtId.setPrefWidth(300);

        card.add(lblId, 0, 0);
        card.add(txtId, 1, 0);

        // --- Row 1: New Status (ComboBox) ---
        Label lblStatus = new Label("New Status:");
        lblStatus.setFont(AppTheme.FONT_LABEL);
        lblStatus.setTextFill(AppTheme.TEXT_DARK);

        // CONCEPT: ComboBox -- a dropdown menu for selecting one option from a list
        cboStatus = new ComboBox<>();
        for (String s : STATUS_OPTIONS) {
            cboStatus.getItems().add(s);
        }
        cboStatus.setStyle("-fx-font: 12 'Segoe UI';");
        cboStatus.setPrefWidth(300);
        cboStatus.getSelectionModel().selectFirst();

        card.add(lblStatus, 0, 1);
        card.add(cboStatus, 1, 1);

        // --- Row 2: Update Button ---
        Button btnUpdate = AppTheme.accentButton("Update Status");
        btnUpdate.setPrefWidth(180);
        btnUpdate.setOnAction(e -> handleUpdate());

        card.add(btnUpdate, 1, 2);

        // --- Row 3: Result label (shown after update attempt) ---
        lblResult = new Label(" ");
        lblResult.setFont(AppTheme.FONT_BODY);

        GridPane.setColumnSpan(lblResult, 2);
        card.add(lblResult, 0, 3);

        // ---- Info tip below card ----
        Label tip = new Label("Tip: Status flow is  Pending  →  In Transit  →  Delivered");
        tip.setFont(AppTheme.FONT_SMALL);
        tip.setTextFill(AppTheme.TEXT_MUTED);

        card.setMaxWidth(700);

        body.getChildren().addAll(card, tip);

        return body;
    }

    // ============================================================
    // METHOD: handleUpdate
    //
    // CONCEPT: RETURN TYPE boolean from updateShipmentStatus()
    //   true  = shipment found and updated
    //   false = no shipment with that ID exists
    //
    // CONCEPT: getSelectedItem() on JComboBox returns Object; we cast to String
    // CONCEPT: Dynamic color feedback for success/failure
    // ============================================================
    private void handleUpdate() {
        String id        = txtId.getText().trim();
        String newStatus = cboStatus.getSelectionModel().getSelectedItem();

        if (id.isEmpty()) {
            lblResult.setTextFill(AppTheme.STATUS_PENDING);
            lblResult.setText("Please enter a Tracking ID first.");
            return;
        }

        // CONCEPT: boolean RETURN TYPE -- tells us if update succeeded
        boolean success = manager.updateShipmentStatus(id, newStatus);

        if (success) {
            // Green feedback for success
            lblResult.setTextFill(AppTheme.STATUS_DELIVERED);
            lblResult.setText("Status updated to '" + newStatus + "' for shipment: " + id.toUpperCase());
            mainWindow.updateStatus("Status updated: [" + id.toUpperCase() + "] → " + newStatus);
            txtId.setText(""); // Clear field after success
        } else {
            // Orange/warning feedback for not found
            lblResult.setTextFill(AppTheme.STATUS_PENDING);
            lblResult.setText("Shipment '" + id + "' not found. Check the Tracking ID.");
        }
    }
}
