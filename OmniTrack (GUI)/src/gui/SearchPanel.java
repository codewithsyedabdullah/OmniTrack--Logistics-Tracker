package gui;

import models.Shipment;
import services.LogisticsManager;
import exceptions.InvalidTrackingIdException;

import javax.swing.*;
import java.awt.*;

// ============================================================
// CONCEPT: INHERITANCE -- SearchPanel EXTENDS JPanel
//
// Demonstrates:
//   - Custom Exception handling (InvalidTrackingIdException)
//   - Polymorphism: result display calls toString() on actual subclass
//   - null check pattern (search returns null if not found)
//   - GridBagLayout for form + result layout
// ============================================================
public class SearchPanel extends JPanel {

    private final LogisticsManager manager;

    private JTextField txtId;
    private JTextArea  resultArea;
    private JLabel     resultTitle;

    public SearchPanel(LogisticsManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(AppTheme.CONTENT_BG);

        add(AppTheme.createPanelHeader("  Search Shipment"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 0));
        body.setBackground(AppTheme.CONTENT_BG);
        body.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // ---- Search bar at top ----
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchBar.setBackground(AppTheme.CARD_BG);
        searchBar.setBorder(AppTheme.cardBorder());

        JLabel lbl = new JLabel("Tracking ID:");
        lbl.setFont(AppTheme.FONT_LABEL);
        lbl.setForeground(AppTheme.TEXT_DARK);

        txtId = AppTheme.inputField();
        txtId.setPreferredSize(new Dimension(280, 34));
        txtId.setToolTipText("Enter ID like AIR-0001 or GND-0002");

        JButton btnSearch = AppTheme.accentButton("Search");

        // CONCEPT: LAMBDA ActionListener -- button triggers handleSearch()
        btnSearch.addActionListener(e -> handleSearch());

        // Also search when Enter is pressed in the text field
        txtId.addActionListener(e -> handleSearch());

        searchBar.add(lbl);
        searchBar.add(txtId);
        searchBar.add(btnSearch);

        // ---- Result panel ----
        JPanel resultCard = new JPanel(new BorderLayout());
        resultCard.setBackground(AppTheme.CARD_BG);
        resultCard.setBorder(AppTheme.cardBorder());

        resultTitle = new JLabel("Enter a Tracking ID above and click Search.");
        resultTitle.setFont(AppTheme.FONT_LABEL);
        resultTitle.setForeground(AppTheme.TEXT_MUTED);
        resultTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // CONCEPT: JTextArea for multi-line result display
        // setEditable(false) = read-only; setOpaque(false) = see-through bg
        resultArea = new JTextArea(12, 40);
        resultArea.setFont(AppTheme.FONT_MONO);
        resultArea.setEditable(false);
        resultArea.setBackground(new Color(248, 250, 253));
        resultArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235), 1),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        resultArea.setVisible(false); // Hidden until a search is performed

        resultCard.add(resultTitle, BorderLayout.NORTH);
        resultCard.add(resultArea, BorderLayout.CENTER);

        body.add(searchBar,  BorderLayout.NORTH);
        body.add(Box.createVerticalStrut(14), BorderLayout.CENTER);
        body.add(resultCard, BorderLayout.SOUTH);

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
                resultTitle.setForeground(AppTheme.STATUS_DELIVERED);
                resultTitle.setText("Shipment found:  " + found.getTrackingId());

                // CONCEPT: POLYMORPHISM -- toString() of actual subclass is called
                // It appends flight number / vehicle plate depending on type
                resultArea.setText(found.toString());
                resultArea.setVisible(true);
                resultArea.setCaretPosition(0); // Scroll to top

            } else {
                resultTitle.setForeground(AppTheme.STATUS_PENDING);
                resultTitle.setText("No shipment found with ID: '" + id + "'   (tip: AIR-0001, GND-0002)");
                resultArea.setVisible(false);
            }

        } catch (InvalidTrackingIdException ex) {
            // CONCEPT: CATCHING CUSTOM EXCEPTION
            resultTitle.setForeground(AppTheme.STATUS_PENDING);
            resultTitle.setText("Error: " + ex.getMessage());
            resultArea.setVisible(false);
        }
    }
}
