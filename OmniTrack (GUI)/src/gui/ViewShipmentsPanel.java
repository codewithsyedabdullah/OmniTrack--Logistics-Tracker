package gui;

import models.Shipment;
import services.LogisticsManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import java.util.ArrayList;

// ============================================================
// CONCEPT: INHERITANCE -- ViewShipmentsPanel EXTENDS VBox
// We extend VBox so this can be placed inside any container
// (specifically the StackPane in MainWindow).
//
// This panel demonstrates:
//   - TableView + ObservableList (displaying ArrayList data in rows)
//   - Custom TableCell (color-coding the Status column)
//   - POLYMORPHISM: calling getClass().getSimpleName() on Shipment
//     objects returns "AirShipment" or "GroundShipment" at runtime
// ============================================================
public class ViewShipmentsPanel extends VBox {

    // Simple data class for TableView
    class ShipmentRow {
        private final String index;
        private final String trackingId;
        private final String type;
        private final String sender;
        private final String receiver;
        private final String destination;
        private final String weight;
        private final String status;
        private final String cost;

        public ShipmentRow(String index, String trackingId, String type, String sender, String receiver, String destination, String weight, String status, String cost) {
            this.index = index;
            this.trackingId = trackingId;
            this.type = type;
            this.sender = sender;
            this.receiver = receiver;
            this.destination = destination;
            this.weight = weight;
            this.status = status;
            this.cost = cost;
        }

        public String getIndex() { return index; }
        public String getTrackingId() { return trackingId; }
        public String getType() { return type; }
        public String getSender() { return sender; }
        public String getReceiver() { return receiver; }
        public String getDestination() { return destination; }
        public String getWeight() { return weight; }
        public String getStatus() { return status; }
        public String getCost() { return cost; }
    }

    // CONCEPT: ENCAPSULATION -- private references to data and UI
    private final LogisticsManager manager;
    private final MainWindow       mainWindow;

    // TableView requires an ObservableList as its data source
    private ObservableList<ShipmentRow> tableData;
    private TableView<ShipmentRow> table;
    private Label countLabel;

    // ============================================================
    // CONCEPT: CONSTRUCTOR with parameters
    // ============================================================
    public ViewShipmentsPanel(LogisticsManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;

        // CONCEPT: LAYOUT MANAGER -- VBox for this panel
        setSpacing(10);
        setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));
        setPadding(new Insets(10));

        getChildren().addAll(buildHeader(), buildTable(), buildToolbar());
    }

    // ---- HEADER BAR ----
    private HBox buildHeader() {
        HBox header = AppTheme.createPanelHeader("  View All Shipments");
        countLabel = new Label("Loading...");
        countLabel.setFont(AppTheme.FONT_BODY);
        countLabel.setTextFill(AppTheme.TEXT_MUTED);
        countLabel.setPadding(new Insets(0, 20, 0, 0));
        header.setPrefHeight(55);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(spacer, countLabel);
        return header;
    }

    // ---- TABLEVIEW ----
    private ScrollPane buildTable() {
        tableData = FXCollections.observableArrayList();
        table = new TableView<>(tableData);
        table.setEditable(false);
        table.setPrefHeight(400);

        // Create columns
        TableColumn<ShipmentRow, String> colIndex = new TableColumn<>("#");
        colIndex.setCellValueFactory(new PropertyValueFactory<>("index"));
        colIndex.setPrefWidth(40);
        colIndex.setStyle("-fx-alignment: CENTER;");

        TableColumn<ShipmentRow, String> colTrackingId = new TableColumn<>("Tracking ID");
        colTrackingId.setCellValueFactory(new PropertyValueFactory<>("trackingId"));
        colTrackingId.setPrefWidth(100);

        TableColumn<ShipmentRow, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(110);

        TableColumn<ShipmentRow, String> colSender = new TableColumn<>("Sender");
        colSender.setCellValueFactory(new PropertyValueFactory<>("sender"));
        colSender.setPrefWidth(120);

        TableColumn<ShipmentRow, String> colReceiver = new TableColumn<>("Receiver");
        colReceiver.setCellValueFactory(new PropertyValueFactory<>("receiver"));
        colReceiver.setPrefWidth(120);

        TableColumn<ShipmentRow, String> colDestination = new TableColumn<>("Destination");
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destination"));
        colDestination.setPrefWidth(120);

        TableColumn<ShipmentRow, String> colWeight = new TableColumn<>("Weight (kg)");
        colWeight.setCellValueFactory(new PropertyValueFactory<>("weight"));
        colWeight.setPrefWidth(85);
        colWeight.setStyle("-fx-alignment: CENTER;");

        TableColumn<ShipmentRow, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(95);
        colStatus.setCellFactory(column -> new TableCell<ShipmentRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setFont(AppTheme.FONT_BODY);
                    switch (item) {
                        case "Pending":
                            setTextFill(AppTheme.STATUS_PENDING);
                            break;
                        case "In Transit":
                            setTextFill(AppTheme.STATUS_TRANSIT);
                            break;
                        case "Delivered":
                            setTextFill(AppTheme.STATUS_DELIVERED);
                            break;
                        default:
                            setTextFill(AppTheme.TEXT_DARK);
                    }
                }
            }
        });

        TableColumn<ShipmentRow, String> colCost = new TableColumn<>("Cost ($)");
        colCost.setCellValueFactory(new PropertyValueFactory<>("cost"));
        colCost.setPrefWidth(85);
        colCost.setStyle("-fx-alignment: CENTER;");

        table.getColumns().addAll(colIndex, colTrackingId, colType, colSender, colReceiver, colDestination, colWeight, colStatus, colCost);

        // Row factory for alternating colors
        table.setRowFactory(tv -> new TableRow<ShipmentRow>() {
            @Override
            protected void updateItem(ShipmentRow item, boolean empty) {
                super.updateItem(item, empty);
                if (getIndex() % 2 == 0) {
                    setStyle("-fx-background-color: " + toRgbString(AppTheme.TABLE_EVEN_ROW) + ";");
                } else {
                    setStyle("-fx-background-color: " + toRgbString(AppTheme.TABLE_ODD_ROW) + ";");
                }
            }
        });

        ScrollPane scroll = new ScrollPane(table);
        scroll.setFitToWidth(true);
        scroll.setPadding(new Insets(10, 10, 0, 10));
        return scroll;
    }

    private String toRgbString(Color color) {
        return String.format("rgb(%d,%d,%d)", (int)(color.getRed()*255), (int)(color.getGreen()*255), (int)(color.getBlue()*255));
    }

    // ---- TOOLBAR (Refresh + Sort) ----
    private HBox buildToolbar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(0, 10, 8, 10));
        bar.setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));

        Button btnRefresh = AppTheme.accentButton("Refresh");
        Button btnSort    = AppTheme.accentButton("Sort by Weight");

        btnRefresh.setOnAction(e -> refresh());

        btnSort.setOnAction(e -> {
            manager.sortByWeight();
            refresh();
            mainWindow.updateStatus("Shipments sorted by weight (lightest first).");
        });

        bar.getChildren().addAll(btnRefresh, btnSort);
        return bar;
    }

    // ============================================================
    // METHOD: refresh()
    // Called every time this panel becomes visible (from MainWindow.showCard)
    // and after any add/update operation.
    //
    // CONCEPT: FOR-EACH LOOP -- iterates ArrayList<Shipment> and
    // adds each row to the ObservableList.
    // CONCEPT: POLYMORPHISM -- getClass().getSimpleName() returns the
    // actual subclass name ("AirShipment"/"GroundShipment") at runtime.
    // ============================================================
    public void refresh() {
        // Clear all current rows
        tableData.clear();

        // CONCEPT: getAllShipments() returns defensive copy of ArrayList
        ArrayList<Shipment> all = manager.getAllShipments();

        // CONCEPT: for loop with index -- we need the row number too
        for (int i = 0; i < all.size(); i++) {
            Shipment s = all.get(i);

            // CONCEPT: POLYMORPHISM -- s.calculateShippingCost() calls
            // the overridden version in AirShipment or GroundShipment
            ShipmentRow row = new ShipmentRow(
                String.valueOf(i + 1),
                s.getTrackingId(),
                s.getClass().getSimpleName().replace("Shipment", ""), // "Air" or "Ground"
                s.getSenderName(),
                s.getReceiverName(),
                s.getDestination(),
                String.format("%.2f", s.getWeightKg()),
                s.getStatus(),
                String.format("%.2f", s.calculateShippingCost())
            );
            tableData.add(row);
        }

        countLabel.setText(all.size() + " shipment(s)   ");
        mainWindow.updateStatus("Showing " + all.size() + " shipment(s).");
    }
}
