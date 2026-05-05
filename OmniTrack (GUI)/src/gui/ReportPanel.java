package gui;

import models.Shipment;
import services.LogisticsManager;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

// ============================================================
// ReportPanel — Pure JavaFX default styling.
// ============================================================
public class ReportPanel extends VBox {

    private final LogisticsManager manager;
    private TextArea reportArea;
    private Label    totalLabel;

    public ReportPanel(LogisticsManager manager) {
        this.manager = manager;
        setSpacing(10);
        setPadding(new Insets(10));
        getChildren().addAll(AppTheme.createPanelHeader("Summary Report"), buildBody());
    }

    private VBox buildBody() {
        VBox body = new VBox(10);
        body.setPadding(new Insets(14, 20, 14, 20));

        // ---- Toolbar ----
        HBox toolbar = new HBox(10);

        Button btnRefresh = AppTheme.accentButton("Generate Report");
        btnRefresh.setOnAction(e -> refresh());

        totalLabel = new Label();
        totalLabel.setFont(AppTheme.FONT_BODY);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        toolbar.getChildren().addAll(btnRefresh, spacer, totalLabel);

        // ---- Report display (TextArea) ----
        reportArea = new TextArea();
        reportArea.setFont(AppTheme.FONT_MONO);
        reportArea.setStyle("-fx-font-family: 'Consolas', monospace;");
        reportArea.setEditable(false);
        reportArea.setWrapText(false);

        ScrollPane scroll = new ScrollPane(reportArea);

        body.getChildren().addAll(toolbar, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        return body;
    }

    public void refresh() {
        String report = manager.generateSummaryReport();
        reportArea.setText(report);
        reportArea.positionCaret(0); // Scroll to top

        int count = manager.getShipmentCount();
        totalLabel.setText("Active shipments: " + count
            + "   |   Total ever created: " + Shipment.getTotalShipmentsCreated());
    }
}
