package gui;

import models.Shipment;
import services.LogisticsManager;
import exceptions.InvalidTrackingIdException;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

// ============================================================
// SearchPanel — Pure JavaFX default styling.
// ============================================================
public class SearchPanel extends VBox {

    private final LogisticsManager manager;

    private TextField txtId;
    private TextArea resultArea;
    private Label resultTitle;

    public SearchPanel(LogisticsManager manager) {
        this.manager = manager;
        setSpacing(10);
        setPadding(new Insets(10));
        getChildren().addAll(AppTheme.createPanelHeader("Search Shipment"), buildBody());
    }

    private VBox buildBody() {
        VBox body = new VBox(10);
        body.setPadding(new Insets(20, 40, 20, 40));

        // ---- Search bar ----
        HBox searchBar = new HBox(10);
        searchBar.setPadding(new Insets(10));

        Label lbl = new Label("Tracking ID:");
        lbl.setFont(AppTheme.FONT_LABEL);

        txtId = AppTheme.inputField();
        txtId.setPrefWidth(280);

        Button btnSearch = AppTheme.accentButton("Search");
        btnSearch.setOnAction(e -> handleSearch());
        txtId.setOnAction(e -> handleSearch());

        searchBar.getChildren().addAll(lbl, txtId, btnSearch);

        // ---- Result panel ----
        VBox resultCard = new VBox(10);
        resultCard.setPadding(new Insets(15));

        resultTitle = new Label("Enter a Tracking ID above and click Search.");
        resultTitle.setFont(AppTheme.FONT_LABEL);

        resultArea = new TextArea();
        resultArea.setFont(AppTheme.FONT_MONO);
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefHeight(250);
        resultArea.setVisible(false);

        resultCard.getChildren().addAll(resultTitle, resultArea);

        body.getChildren().addAll(searchBar, resultCard);
        VBox.setVgrow(resultCard, Priority.ALWAYS);

        return body;
    }

    private void handleSearch() {
        String id = txtId.getText().trim();
        try {
            Shipment found = manager.searchByTrackingId(id);
            if (found != null) {
                resultTitle.setText("Shipment found:  " + found.getTrackingId());
                resultArea.setText(found.toString());
                resultArea.setVisible(true);
            } else {
                resultTitle.setText("No shipment found with ID: '" + id + "'   (tip: AIR-0001, GND-0002)");
                resultArea.setVisible(false);
            }
        } catch (InvalidTrackingIdException ex) {
            resultTitle.setText("Error: " + ex.getMessage());
            resultArea.setVisible(false);
        }
    }
}
