package gui;

import models.AirShipment;
import models.GroundShipment;
import models.Shipment;
import services.LogisticsManager;
import exceptions.InvalidWeightException;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

// ============================================================
// AddShipmentPanel — Pure JavaFX default styling.
// ============================================================
public class AddShipmentPanel extends VBox {

    private final LogisticsManager manager;
    private final MainWindow       mainWindow;

    private TextField txtSender, txtReceiver, txtDest, txtDate, txtWeight;
    private TextField txtFlight;
    private ComboBox<String> cboPriority;
    private TextField txtPlate, txtDistance;
    private CheckBox chkFragile;

    private RadioButton rbAir, rbGround;
    private GridPane airFieldsGrid;
    private GridPane groundFieldsGrid;

    private static final String TYPE_AIR    = "AIR";
    private static final String TYPE_GROUND = "GND";

    public AddShipmentPanel(LogisticsManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;

        setSpacing(0);
        ScrollPane formScroll = buildForm();
        VBox.setVgrow(formScroll, Priority.ALWAYS);
        getChildren().addAll(AppTheme.createPanelHeader("Add New Shipment"), formScroll);
    }

    private ScrollPane buildForm() {
        GridPane form = new GridPane();
        form.setPadding(new Insets(24, 48, 24, 48));
        form.setHgap(14);
        form.setVgap(14);

        ColumnConstraints labelCol = new ColumnConstraints(160);
        labelCol.setHalignment(javafx.geometry.HPos.RIGHT);
        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        fieldCol.setMinWidth(250);
        form.getColumnConstraints().addAll(labelCol, fieldCol);

        int row = 0;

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

        HBox radioBox = new HBox(20, rbAir, rbGround);
        radioBox.setAlignment(Pos.CENTER_LEFT);
        form.add(radioBox, 0, row++, 2, 1);

        form.add(new Separator(), 0, row++, 2, 1);

        Label commonLabel = new Label("Common Details");
        commonLabel.setFont(AppTheme.FONT_PANEL_HEAD);
        form.add(commonLabel, 0, row++, 2, 1);

        txtSender   = AppTheme.inputField();
        txtReceiver = AppTheme.inputField();
        txtDest     = AppTheme.inputField();
        txtDate     = AppTheme.inputField();
        txtDate.setText("2025-01-15");
        txtDate.setPromptText("e.g. 2025-06-30");
        txtWeight   = AppTheme.inputField();
        txtWeight.setPromptText("e.g. 12.5");

        txtSender.setPromptText("Full name of sender");
        txtReceiver.setPromptText("Full name of receiver");
        txtDest.setPromptText("City or address");

        addFormRow(form, row++, "Sender Name:",       txtSender);
        addFormRow(form, row++, "Receiver Name:",     txtReceiver);
        addFormRow(form, row++, "Destination City:",  txtDest);
        addFormRow(form, row++, "Date (YYYY-MM-DD):", txtDate);
        addFormRow(form, row++, "Weight (kg):",       txtWeight);

        form.add(new Separator(), 0, row++, 2, 1);

        Label specificLabel = new Label("Type-Specific Details");
        specificLabel.setFont(AppTheme.FONT_PANEL_HEAD);
        form.add(specificLabel, 0, row++, 2, 1);

        airFieldsGrid    = buildAirGrid();
        groundFieldsGrid = buildGroundGrid();

        VBox typeContainer = new VBox(0);
        typeContainer.getChildren().addAll(airFieldsGrid, groundFieldsGrid);
        form.add(typeContainer, 0, row++, 2, 1);

        airFieldsGrid.setVisible(true);
        airFieldsGrid.setManaged(true);
        groundFieldsGrid.setVisible(false);
        groundFieldsGrid.setManaged(false);

        rbAir.setOnAction(e    -> showTypeFields(TYPE_AIR));
        rbGround.setOnAction(e -> showTypeFields(TYPE_GROUND));

        form.add(new Separator(), 0, row++, 2, 1);

        Button btnAdd = AppTheme.accentButton("Add Shipment");
        btnAdd.setPrefSize(200, 44);
        btnAdd.setOnAction(e -> handleSubmit());

        Button btnClear = new Button("Clear Form");
        btnClear.setFont(AppTheme.FONT_BODY);
        btnClear.setPrefSize(130, 44);
        btnClear.setOnAction(e -> clearForm());

        HBox btnBox = new HBox(14, btnAdd, btnClear);
        btnBox.setAlignment(Pos.CENTER_LEFT);
        form.add(btnBox, 1, row++);

        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        return scroll;
    }

    private void addFormRow(GridPane form, int row, String labelText, Control field) {
        Label lbl = new Label(labelText);
        lbl.setFont(AppTheme.FONT_BODY);
        form.add(lbl, 0, row);
        form.add(field, 1, row);
    }

    private GridPane buildAirGrid() {
        GridPane g = new GridPane();
        g.setHgap(14); g.setVgap(14);
        g.setPadding(new Insets(0, 0, 4, 0));

        ColumnConstraints lc = new ColumnConstraints(160);
        lc.setHalignment(javafx.geometry.HPos.RIGHT);
        ColumnConstraints fc = new ColumnConstraints();
        fc.setHgrow(Priority.ALWAYS);
        fc.setMinWidth(250);
        g.getColumnConstraints().addAll(lc, fc);

        txtFlight   = AppTheme.inputField();
        txtFlight.setPromptText("e.g. PK-301");
        cboPriority = new ComboBox<>();
        cboPriority.getItems().addAll("STANDARD", "EXPRESS");
        cboPriority.setValue("STANDARD");
        cboPriority.setPrefWidth(250);

        Label lFlight   = new Label("Flight Number:");
        Label lPriority = new Label("Priority Level:");
        lFlight.setFont(AppTheme.FONT_BODY);
        lPriority.setFont(AppTheme.FONT_BODY);

        g.add(lFlight,    0, 0); g.add(txtFlight,   1, 0);
        g.add(lPriority,  0, 1); g.add(cboPriority, 1, 1);
        return g;
    }

    private GridPane buildGroundGrid() {
        GridPane g = new GridPane();
        g.setHgap(14); g.setVgap(14);
        g.setPadding(new Insets(0, 0, 4, 0));

        ColumnConstraints lc = new ColumnConstraints(160);
        lc.setHalignment(javafx.geometry.HPos.RIGHT);
        ColumnConstraints fc = new ColumnConstraints();
        fc.setHgrow(Priority.ALWAYS);
        fc.setMinWidth(250);
        g.getColumnConstraints().addAll(lc, fc);

        txtPlate    = AppTheme.inputField();
        txtPlate.setPromptText("e.g. ABC-1234");
        txtDistance = AppTheme.inputField();
        txtDistance.setPromptText("e.g. 350.0");
        chkFragile  = new CheckBox("Fragile cargo");
        chkFragile.setFont(AppTheme.FONT_BODY);

        Label lPlate    = new Label("License Plate:");
        Label lDistance = new Label("Distance (km):");
        lPlate.setFont(AppTheme.FONT_BODY);
        lDistance.setFont(AppTheme.FONT_BODY);

        g.add(lPlate,    0, 0); g.add(txtPlate,    1, 0);
        g.add(lDistance, 0, 1); g.add(txtDistance, 1, 1);
        g.add(chkFragile, 1, 2);
        return g;
    }

    private void showTypeFields(String type) {
        boolean isAir = TYPE_AIR.equals(type);
        airFieldsGrid.setVisible(isAir);
        airFieldsGrid.setManaged(isAir);
        groundFieldsGrid.setVisible(!isAir);
        groundFieldsGrid.setManaged(!isAir);
    }

    private void handleSubmit() {
        try {
            String sender   = txtSender.getText().trim();
            String receiver = txtReceiver.getText().trim();
            String dest     = txtDest.getText().trim();
            String date     = txtDate.getText().trim();

            if (sender.isEmpty() || receiver.isEmpty() || dest.isEmpty() || date.isEmpty()) {
                showError("All fields are required.\nPlease fill in Sender, Receiver, Destination, and Date.");
                return;
            }

            if (txtWeight.getText().trim().isEmpty()) {
                showError("Please enter the weight (kg).");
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
                String plate = txtPlate.getText().trim();
                if (txtDistance.getText().trim().isEmpty()) {
                    showError("Please enter the distance (km)."); return;
                }

                double distance = Double.parseDouble(txtDistance.getText().trim());
                boolean fragile = chkFragile.isSelected();
                String trackId  = "GND-" + String.format("%04d", nextNum);

                if (plate.isEmpty()) { showError("Please enter the vehicle license plate."); return; }
                newShipment = new GroundShipment(trackId, sender, receiver, dest, weight, date, plate, distance, fragile);
            }

            manager.addShipment(newShipment);
            mainWindow.updateStatus("Shipment [" + newShipment.getTrackingId() + "] added successfully!");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Shipment added successfully!");
            alert.setContentText(
                "Tracking ID : " + newShipment.getTrackingId() +
                "\nType        : " + newShipment.getClass().getSimpleName() +
                "\nCost        : $" + String.format("%.2f", newShipment.calculateShippingCost())
            );
            alert.showAndWait();

            clearForm();
            mainWindow.showCard(MainWindow.CARD_VIEW);

        } catch (NumberFormatException ex) {
            showError("Invalid number format.\nWeight and Distance must be numbers (e.g., 12.5).");
        } catch (InvalidWeightException ex) {
            showError("Validation Error:\n" + ex.getMessage());
        }
    }

    private void clearForm() {
        txtSender.clear();   txtReceiver.clear(); txtDest.clear();
        txtDate.setText("2025-01-15"); txtWeight.clear();
        txtFlight.clear();   txtPlate.clear(); txtDistance.clear();
        chkFragile.setSelected(false);
        cboPriority.setValue("STANDARD");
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
