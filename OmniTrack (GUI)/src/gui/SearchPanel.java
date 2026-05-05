package gui;

import models.Shipment;
import services.LogisticsManager;
import exceptions.InvalidTrackingIdException;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

// ============================================================
// CONCEPT: INHERITANCE -- SearchPanel EXTENDS VBox
//
// Demonstrates:
//   - Custom Exception handling (InvalidTrackingIdException)
//   - Polymorphism: result display calls toString() on actual subclass
//   - null check pattern (search returns null if not found)
// ============================================================
public class SearchPanel extends VBox {

    private final LogisticsManager manager;

    private TextField txtId;
    private TextArea resultArea;
    private Label resultTitle;

    public SearchPanel(LogisticsManager manager) {
        this.manager = manager;
        setSpacing(10);
        setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));
        setPadding(new Insets(10));

        getChildren().addAll(AppTheme.createPanelHeader("  Search Shipment"), buildBody());
    }

    private VBox buildBody() {
        VBox body = new VBox(10);
        body.setBackground(new Background(new BackgroundFill(AppTheme.CONTENT_BG, null, null)));
        body.setPadding(new Insets(20, 40, 20, 40));

        // ---- Search bar ----
        HBox searchBar = new HBox(10);
        searchBar.setBackground(new Background(new BackgroundFill(AppTheme.CARD_BG, null, null)));
        searchBar.setBorder(AppTheme.cardBorder());
        searchBar.setPadding(new Insets(10));
        searchBar.setStyle("-fx-border-radius: 4; -fx-border-color: #d2dceb; -fx-border-width: 1;");

        Label lbl = new Label("Tracking ID:");
        lbl.setFont(AppTheme.FONT_LABEL);
        lbl.setTextFill(AppTheme.TEXT_DARK);

        txtId = AppTheme.inputField();
        txtId.setPrefWidth(280);

        Button btnSearch = AppTheme.accentButton("Search");
        btnSearch.setOnAction(e -> handleSearch());

        // Also search when Enter is pressed
        txtId.setOnAction(e -> handleSearch());

        searchBar.getChildren().addAll(lbl, txtId, btnSearch);

        // ---- Result panel ----
        VBox resultCard = new VBox(10);
        resultCard.setBackground(new Background(new BackgroundFill(AppTheme.CARD_BG, null, null)));
        resultCard.setBorder(AppTheme.cardBorder());
        resultCard.setPadding(new Insets(15));

        resultTitle = new Label("Enter a Tracking ID above and click Search.");
        resultTitle.setFont(AppTheme.FONT_LABEL);
        resultTitle.setTextFill(AppTheme.TEXT_MUTED);

        resultArea = new TextArea();
        resultArea.setFont(AppTheme.FONT_MONO);
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefHeight(250);
        resultArea.setStyle("-fx-control-inner-background: #f8fafd;");
        resultArea.setVisible(false);

        resultCard.getChildren().addAll(resultTitle, resultArea);

        body.getChildren().addAll(searchBar, resultCard);
        VBox.setVgrow(resultCard, Priority.ALWAYS);

        return body;
    }

    // ============================================================
    // METHOD: handleSearch
    //
    // CONCEPT: TRY-CATCH for InvalidTrackingIdException
    // CONCEPT: null CHECK -- searchByTrackingId returns null if not found
    // CONCEPT: POLYMORPHISM -- toString() calls overridden version
    //   in AirShipment or GroundShipment, which includes extra fields
    // ============================================================
    private void handleSearch() {
        String id = txtId.getText().trim();

        try {
            // CONCEPT: CUSTOM EXCEPTION -- throws if id is blank
            Shipment found = manager.searchByTrackingId(id);

            // CONCEPT: null CHECK with if-else
            if (found != null) {
                resultTitle.setTextFill(AppTheme.STATUS_DELIVERED);
                resultTitle.setText("Shipment found:  " + found.getTrackingId());

                // CONCEPT: POLYMORPHISM -- toString() of actual subclass is called
                // It appends flight number / vehicle plate depending on type
                resultArea.setText(found.toString());
                resultArea.setVisible(true);

            } else {
                resultTitle.setTextFill(AppTheme.STATUS_PENDING);
                resultTitle.setText("No shipment found with ID: '" + id + "'   (tip: AIR-0001, GND-0002)");
                resultArea.setVisible(false);
            }

        } catch (InvalidTrackingIdException ex) {
            // CONCEPT: CATCHING CUSTOM EXCEPTION
            resultTitle.setTextFill(AppTheme.STATUS_PENDING);
            resultTitle.setText("Error: " + ex.getMessage());
            resultArea.setVisible(false);
        }
    }
}
