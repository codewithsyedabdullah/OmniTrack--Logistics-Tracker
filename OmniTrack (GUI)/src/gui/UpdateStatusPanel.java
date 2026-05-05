package gui;

import services.LogisticsManager;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

// ============================================================
// UpdateStatusPanel — Pure JavaFX default styling.
// ============================================================
public class UpdateStatusPanel extends VBox {

    private final LogisticsManager manager;
    private final MainWindow       mainWindow;

    private TextField    txtId;
    private ComboBox<String> cboStatus;
    private Label        lblResult;

    private static final String[] STATUS_OPTIONS = {"Pending", "In Transit", "Delivered"};

    public UpdateStatusPanel(LogisticsManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setSpacing(10);
        setPadding(new Insets(10));
        getChildren().addAll(AppTheme.createPanelHeader("Update Shipment Status"), buildBody());
    }

    private VBox buildBody() {
        VBox body = new VBox(10);
        body.setPadding(new Insets(30, 60, 20, 60));

        // ---- Card ----
        GridPane card = new GridPane();
        card.setHgap(10);
        card.setVgap(10);
        card.setPadding(new Insets(10));

        Label lblId = new Label("Tracking ID:");
        lblId.setFont(AppTheme.FONT_LABEL);

        txtId = AppTheme.inputField();
        txtId.setPrefWidth(300);

        card.add(lblId, 0, 0);
        card.add(txtId, 1, 0);

        Label lblStatus = new Label("New Status:");
        lblStatus.setFont(AppTheme.FONT_LABEL);

        cboStatus = new ComboBox<>();
        for (String s : STATUS_OPTIONS) {
            cboStatus.getItems().add(s);
        }
        cboStatus.setPrefWidth(300);
        cboStatus.getSelectionModel().selectFirst();

        card.add(lblStatus, 0, 1);
        card.add(cboStatus, 1, 1);

        Button btnUpdate = AppTheme.accentButton("Update Status");
        btnUpdate.setPrefWidth(180);
        btnUpdate.setOnAction(e -> handleUpdate());

        card.add(btnUpdate, 1, 2);

        lblResult = new Label(" ");
        lblResult.setFont(AppTheme.FONT_BODY);

        GridPane.setColumnSpan(lblResult, 2);
        card.add(lblResult, 0, 3);

        Label tip = new Label("Tip: Status flow is  Pending  →  In Transit  →  Delivered");
        tip.setFont(AppTheme.FONT_SMALL);

        card.setMaxWidth(700);
        body.getChildren().addAll(card, tip);
        return body;
    }

    private void handleUpdate() {
        String id        = txtId.getText().trim();
        String newStatus = cboStatus.getSelectionModel().getSelectedItem();

        if (id.isEmpty()) {
            lblResult.setText("Please enter a Tracking ID first.");
            return;
        }

        boolean success = manager.updateShipmentStatus(id, newStatus);
        if (success) {
            lblResult.setText("Status updated to '" + newStatus + "' for shipment: " + id.toUpperCase());
            mainWindow.updateStatus("Status updated: [" + id.toUpperCase() + "] → " + newStatus);
            txtId.setText(""); // Clear field after success
        } else {
            lblResult.setText("Shipment '" + id + "' not found. Check the Tracking ID.");
        }
    }
}
