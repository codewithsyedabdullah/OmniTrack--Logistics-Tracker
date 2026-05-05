package gui;

import models.AirShipment;
import models.GroundShipment;
import models.Shipment;
import services.LogisticsManager;
import exceptions.InvalidWeightException;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

// ============================================================
// CONCEPT: AddShipmentPanel EXTENDS VBox
//
// This panel demonstrates the most Java concepts in one place:
//   - WRAPPER CLASSES: Double.parseDouble() for weight/distance
//   - CUSTOM EXCEPTIONS: try-catch for InvalidWeightException
//   - POLYMORPHISM: creates AirShipment or GroundShipment object
//     then stores it as Shipment (base type) reference
//   - STATIC VARIABLE: reads Shipment.getTotalShipmentsCreated()
//     to generate the next unique tracking ID
//   - EVENT-DRIVEN PROGRAMMING: Event handlers on radio buttons
//     to show/hide type-specific form fields
// ============================================================
public class AddShipmentPanel extends VBox {

    private final LogisticsManager manager;
    private final MainWindow       mainWindow;

    // --- Common form fields ---
    private TextField txtSender, txtReceiver, txtDest, txtDate, txtWeight;

    // --- Air-specific fields ---
    private TextField txtFlight;
    private ComboBox<String> cboPriority;

    // --- Ground-specific fields ---
    private TextField txtPlate, txtDistance;
    private CheckBox chkFragile;

    // --- Type selection ---
    private RadioButton rbAir, rbGround;

    // StackPane to swap Air/Ground specific fields
    private StackPane typeCardPanel;

    private static final String TYPE_AIR    = "AIR";
    private static final String TYPE_GROUND = "GND";

    public AddShipmentPanel(LogisticsManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;

        setSpacing(10);
        setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));
        setPadding(new Insets(10));

        getChildren().addAll(AppTheme.createPanelHeader("  Add New Shipment"), buildForm());
    }

    // ============================================================
    // METHOD: buildForm -- assembles the input form
    // Uses GridPane for label + field alignment.
    // ============================================================
    private ScrollPane buildForm() {
        GridPane form = new GridPane();
        form.setBackground(new Background(new BackgroundFill(AppTheme.CARD_BG, null, null)));
        form.setPadding(new Insets(20, 40, 20, 40));
        form.setHgap(10);
        form.setVgap(10);

        int row = 0;

        // ---- Section: Shipment Type (Radio Buttons) ----
        Label typeLabel = new Label("Shipment Type");
        typeLabel.setFont(AppTheme.FONT_PANEL_HEAD);
        form.add(typeLabel, 0, row++, 2, 1);

        rbAir    = new RadioButton("Air Shipment  (faster, costlier)");
        rbGround = new RadioButton("Ground Shipment  (distance-based)");
        rbAir.setFont(AppTheme.FONT_BODY);
        rbGround.setFont(AppTheme.FONT_BODY);
        rbAir.setSelected(true);

        ToggleGroup group = new ToggleGroup();
        rbAir.setToggleGroup(group);
        rbGround.setToggleGroup(group);

        HBox radioBox = new HBox(10, rbAir, rbGround);
        form.add(radioBox, 0, row++, 2, 1);

        // ---- Section: Common Fields ----
        Label commonLabel = new Label("Common Details");
        commonLabel.setFont(AppTheme.FONT_PANEL_HEAD);
        form.add(commonLabel, 0, row++, 2, 1);

        txtSender   = AppTheme.inputField();
        txtReceiver = AppTheme.inputField();
        txtDest     = AppTheme.inputField();
        txtDate     = AppTheme.inputField(); txtDate.setText("2025-01-15");
        txtWeight   = AppTheme.inputField();

        addFormRow(form, row++, "Sender Name:",      txtSender);
        addFormRow(form, row++, "Receiver Name:",    txtReceiver);
        addFormRow(form, row++, "Destination City:", txtDest);
        addFormRow(form, row++, "Date (YYYY-MM-DD):", txtDate);
        addFormRow(form, row++, "Weight (kg):",      txtWeight);

        // ---- Section: Type-Specific Fields ----
        Label specificLabel = new Label("Type-Specific Details");
        specificLabel.setFont(AppTheme.FONT_PANEL_HEAD);
        form.add(specificLabel, 0, row++, 2, 1);

        typeCardPanel = new StackPane();
        typeCardPanel.getChildren().addAll(buildAirFields(), buildGroundFields());
        form.add(typeCardPanel, 0, row++, 2, 1);

        // Radio button listeners
        rbAir.setOnAction(e -> showTypeFields(TYPE_AIR));
        rbGround.setOnAction(e -> showTypeFields(TYPE_GROUND));

        // ---- Submit Button ----
        Button btnAdd = AppTheme.accentButton("Add Shipment");
        btnAdd.setPrefSize(200, 42);
        btnAdd.setFont(AppTheme.FONT_PANEL_HEAD);
        btnAdd.setOnAction(e -> handleSubmit());

        Button btnClear = new Button("Clear Form");
        btnClear.setFont(AppTheme.FONT_BODY);
        btnClear.setPrefSize(130, 42);
        btnClear.setOnAction(e -> clearForm());

        HBox btnBox = new HBox(10, btnAdd, btnClear);
        form.add(btnBox, 0, row++, 2, 1);

        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        scroll.setPadding(new Insets(10));
        return scroll;
    }

    private void addFormRow(GridPane form, int row, String label, Control field) {
        Label lbl = new Label(label);
        lbl.setFont(AppTheme.FONT_BODY);
        form.add(lbl, 0, row);
        form.add(field, 1, row);
    }

    // ---- Air-specific input sub-panel ----
    private VBox buildAirFields() {
        VBox p = new VBox(10);
        p.setPadding(new Insets(10));

        txtFlight   = AppTheme.inputField();
        cboPriority = new ComboBox<>();
        cboPriority.getItems().addAll("STANDARD", "EXPRESS");
        cboPriority.setValue("STANDARD");
        cboPriority.setPrefWidth(250);

        p.getChildren().addAll(
            new Label("Flight Number:"), txtFlight,
            new Label("Priority Level:"), cboPriority
        );
        return p;
    }

    // ---- Ground-specific input sub-panel ----
    private VBox buildGroundFields() {
        VBox p = new VBox(10);
        p.setPadding(new Insets(10));

        txtPlate    = AppTheme.inputField();
        txtDistance = AppTheme.inputField();
        chkFragile  = new CheckBox("Fragile");

        p.getChildren().addAll(
            new Label("License Plate:"), txtPlate,
            new Label("Distance (km):"), txtDistance,
            chkFragile
        );
        return p;
    }

    private void showTypeFields(String type) {
        if (TYPE_AIR.equals(type)) {
            typeCardPanel.getChildren().get(0).toFront();
        } else {
            typeCardPanel.getChildren().get(1).toFront();
        }
    }

    // ============================================================
    // METHOD: handleSubmit
    // Reads all form fields, validates, and creates the right subclass.
    // ============================================================
    private void handleSubmit() {
        try {
            // --- Read common fields ---
            String sender   = txtSender.getText().trim();
            String receiver = txtReceiver.getText().trim();
            String dest     = txtDest.getText().trim();
            String date     = txtDate.getText().trim();

            // Validate required fields are not empty
            if (sender.isEmpty() || receiver.isEmpty() || dest.isEmpty() || date.isEmpty()) {
                showError("All fields are required. Please fill in every field.");
                return;
            }

            double weight = Double.parseDouble(txtWeight.getText().trim());

            int nextNum = Shipment.getTotalShipmentsCreated() + 1;

            Shipment newShipment;

            if (rbAir.isSelected()) {
                String flight   = txtFlight.getText().trim();
                String priority = cboPriority.getValue();
                String trackId  = "AIR-" + String.format("%04d", nextNum);

                if (flight.isEmpty()) { showError("Please enter a flight number."); return; }

                newShipment = new AirShipment(trackId, sender, receiver, dest, weight, date, flight, priority);

            } else {
                String plate    = txtPlate.getText().trim();
                double distance = Double.parseDouble(txtDistance.getText().trim());
                boolean fragile = chkFragile.isSelected();
                String trackId  = "GND-" + String.format("%04d", nextNum);

                if (plate.isEmpty()) { showError("Please enter the vehicle plate."); return; }

                newShipment = new GroundShipment(trackId, sender, receiver, dest, weight, date, plate, distance, fragile);
            }

            manager.addShipment(newShipment);
            mainWindow.updateStatus("Shipment [" + newShipment.getTrackingId() + "] added successfully!");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Shipment added!");
            alert.setContentText("Tracking ID: " + newShipment.getTrackingId() +
                "\nCost: $" + String.format("%.2f", newShipment.calculateShippingCost()));
            alert.showAndWait();

            clearForm();
            mainWindow.showCard(MainWindow.CARD_VIEW);

        } catch (NumberFormatException ex) {
            showError("Invalid number format.\nWeight and Distance must be numbers (e.g., 12.5).");

        } catch (InvalidWeightException ex) {
            showError("Validation Error:\n" + ex.getMessage());
        }
    }

    // Clears all form fields back to empty/defaults
    private void clearForm() {
        txtSender.setText("");   txtReceiver.setText(""); txtDest.setText("");
        txtDate.setText("2025-01-15"); txtWeight.setText("");
        txtFlight.setText("");   txtPlate.setText(""); txtDistance.setText("");
        chkFragile.setSelected(false);
        rbAir.setSelected(true);
        showTypeFields(TYPE_AIR);
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Input Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
