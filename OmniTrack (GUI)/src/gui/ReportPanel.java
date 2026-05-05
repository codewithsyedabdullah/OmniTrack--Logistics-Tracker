package gui;

import models.Shipment;
import services.LogisticsManager;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

// ============================================================
// CONCEPT: INHERITANCE -- ReportPanel EXTENDS VBox
//
// Demonstrates:
//   - StringBuilder output displayed in a TextArea
//   - Calling generateSummaryReport() which uses a for-each loop,
//     StringBuilder, and polymorphism (calculateShippingCost())
//   - Scrollable TextArea for scrollable long output
// ============================================================
public class ReportPanel extends VBox {

    private final LogisticsManager manager;
    private TextArea reportArea;
    private Label    totalLabel;

    public ReportPanel(LogisticsManager manager) {
        this.manager = manager;
        setSpacing(10);
        setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));
        setPadding(new Insets(10));

        getChildren().addAll(AppTheme.createPanelHeader("  Summary Report"), buildBody());
    }

    private VBox buildBody() {
        VBox body = new VBox(10);
        body.setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));
        body.setPadding(new Insets(14, 20, 14, 20));

        // ---- Toolbar ----
        HBox toolbar = new HBox(10);
        toolbar.setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));

        Button btnRefresh = AppTheme.accentButton("Generate Report");
        btnRefresh.setOnAction(e -> refresh());

        totalLabel = new Label();
        totalLabel.setFont(AppTheme.FONT_BODY);
        totalLabel.setTextFill(AppTheme.TEXT_MUTED);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        toolbar.getChildren().addAll(btnRefresh, spacer, totalLabel);

        // ---- Report display (TextArea) ----
        // CONCEPT: TextArea -- multi-line read-only text display
        // setFont(FONT_MONO) uses a monospace font so columns align perfectly
        reportArea = new TextArea();
        reportArea.setFont(AppTheme.FONT_MONO);
        reportArea.setEditable(false);
        reportArea.setStyle("-fx-control-inner-background: #161e2e; -fx-text-fill: #b4dcff;");
        reportArea.setWrapText(false);

        ScrollPane scroll = new ScrollPane(reportArea);
        scroll.setStyle("-fx-border-color: #324664; -fx-border-width: 1;");

        body.getChildren().addAll(toolbar, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        return body;
    }

    // ============================================================
    // METHOD: refresh
    // Called when panel becomes visible (from MainWindow.showCard)
    // and when user clicks "Generate Report" button.
    //
    // CONCEPT: STRINGBUILDER output -- generateSummaryReport() in
    // LogisticsManager builds the report using StringBuilder, then
    // returns a String. We display it directly in the JTextArea.
    //
    // CONCEPT: POLYMORPHISM -- inside generateSummaryReport(), each
    // shipment's calculateShippingCost() is called, which dispatches
    // to the correct AirShipment or GroundShipment formula at runtime.
    // ============================================================
    public void refresh() {
        // CONCEPT: METHOD CALL with RETURN TYPE String
        String report = manager.generateSummaryReport();
        reportArea.setText(report);
        reportArea.positionCaret(0); // Scroll to top

        int count = manager.getShipmentCount();
        totalLabel.setText("Active shipments: " + count
            + "   |   Total ever created: " + Shipment.getTotalShipmentsCreated());
    }
}
