package gui;

import models.Shipment;
import services.LogisticsManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.ArrayList;

// ============================================================
// ViewShipmentsPanel — shows all shipments in a TableView.
// Pure JavaFX default styling (no custom CSS).
// ShipmentRow MUST be public static for PropertyValueFactory
// reflection to work correctly.
// ============================================================
public class ViewShipmentsPanel extends VBox {

    // MUST be public static — PropertyValueFactory uses reflection.
    public static class ShipmentRow {
        private final String index, trackingId, type, sender, receiver, destination, weight, status, cost;

        public ShipmentRow(String index, String trackingId, String type, String sender,
                           String receiver, String destination, String weight, String status, String cost) {
            this.index = index; this.trackingId = trackingId; this.type = type;
            this.sender = sender; this.receiver = receiver; this.destination = destination;
            this.weight = weight; this.status = status; this.cost = cost;
        }

        public String getIndex()       { return index; }
        public String getTrackingId()  { return trackingId; }
        public String getType()        { return type; }
        public String getSender()      { return sender; }
        public String getReceiver()    { return receiver; }
        public String getDestination() { return destination; }
        public String getWeight()      { return weight; }
        public String getStatus()      { return status; }
        public String getCost()        { return cost; }
    }

    private final LogisticsManager manager;
    private final MainWindow        mainWindow;
    private ObservableList<ShipmentRow> tableData;
    private TableView<ShipmentRow>  table;
    private Label countLabel;

    public ViewShipmentsPanel(LogisticsManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setSpacing(8);
        setPadding(new Insets(10));

        ScrollPane tableScroll = buildTable();
        VBox.setVgrow(tableScroll, Priority.ALWAYS);
        getChildren().addAll(buildHeader(), tableScroll, buildToolbar());
    }

    private HBox buildHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(4, 10, 4, 10));
        Label title = AppTheme.createPanelHeader("View All Shipments");
        countLabel = new Label("Loading...");
        countLabel.setFont(AppTheme.FONT_BODY);
        countLabel.setPadding(new Insets(0, 20, 0, 0));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(title, spacer, countLabel);
        return header;
    }

    private ScrollPane buildTable() {
        tableData = FXCollections.observableArrayList();
        table = new TableView<>(tableData);
        table.setEditable(false);
        table.setMaxHeight(Double.MAX_VALUE);
        table.setPrefHeight(USE_COMPUTED_SIZE);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<ShipmentRow, String> colIndex = makeCol("#",            "index",       45);
        TableColumn<ShipmentRow, String> colId    = makeCol("Tracking ID",  "trackingId", 110);
        TableColumn<ShipmentRow, String> colType  = makeCol("Type",         "type",       110);
        TableColumn<ShipmentRow, String> colSnd   = makeCol("Sender",       "sender",     120);
        TableColumn<ShipmentRow, String> colRcv   = makeCol("Receiver",     "receiver",   120);
        TableColumn<ShipmentRow, String> colDest  = makeCol("Destination",  "destination",120);
        TableColumn<ShipmentRow, String> colWt    = makeCol("Weight (kg)",  "weight",      90);
        TableColumn<ShipmentRow, String> colSt    = makeCol("Status",       "status",     100);
        TableColumn<ShipmentRow, String> colCost  = makeCol("Cost ($)",     "cost",        90);

        table.getColumns().addAll(colIndex, colId, colType, colSnd, colRcv, colDest, colWt, colSt, colCost);

        ScrollPane scroll = new ScrollPane(table);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setPadding(new Insets(4, 10, 0, 10));
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return scroll;
    }

    private TableColumn<ShipmentRow, String> makeCol(String title, String property, double width) {
        TableColumn<ShipmentRow, String> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setPrefWidth(width);
        return col;
    }

    private HBox buildToolbar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(6, 10, 8, 10));
        Button btnRefresh = AppTheme.accentButton("Refresh");
        Button btnSort    = AppTheme.accentButton("Sort by Weight");
        btnRefresh.setOnAction(e -> refresh());
        btnSort.setOnAction(e -> { manager.sortByWeight(); refresh();
            mainWindow.updateStatus("Sorted by weight (lightest first)."); });
        bar.getChildren().addAll(btnRefresh, btnSort);
        return bar;
    }

    // Called every time this panel is shown
    public void refresh() {
        tableData.clear();
        ArrayList<Shipment> all = manager.getAllShipments();
        for (int i = 0; i < all.size(); i++) {
            Shipment s = all.get(i);
            tableData.add(new ShipmentRow(
                String.valueOf(i + 1),
                s.getTrackingId(),
                s.getClass().getSimpleName().replace("Shipment", ""),
                s.getSenderName(), s.getReceiverName(), s.getDestination(),
                String.format("%.2f", s.getWeightKg()),
                s.getStatus(),
                String.format("%.2f", s.calculateShippingCost())
            ));
        }
        countLabel.setText(all.size() + " shipment(s)   ");
        mainWindow.updateStatus("Showing " + all.size() + " shipment(s).");
    }
}
