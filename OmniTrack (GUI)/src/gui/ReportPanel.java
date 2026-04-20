package gui;

import services.LogisticsManager;

import javax.swing.*;
import java.awt.*;

// ============================================================
// CONCEPT: INHERITANCE -- ReportPanel EXTENDS JPanel
//
// Demonstrates:
//   - StringBuilder output displayed in a JTextArea
//   - Calling generateSummaryReport() which uses a for-each loop,
//     StringBuilder, and polymorphism (calculateShippingCost())
//   - JScrollPane wrapping a JTextArea for scrollable long output
// ============================================================
public class ReportPanel extends JPanel {

    private final LogisticsManager manager;
    private JTextArea reportArea;
    private JLabel    totalLabel;

    public ReportPanel(LogisticsManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(AppTheme.CONTENT_BG);

        add(AppTheme.createPanelHeader("  Summary Report"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(AppTheme.CONTENT_BG);
        body.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        // ---- Toolbar ----
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        toolbar.setBackground(AppTheme.CONTENT_BG);

        JButton btnRefresh = AppTheme.accentButton("Generate Report");
        // CONCEPT: LAMBDA ActionListener
        btnRefresh.addActionListener(e -> refresh());

        totalLabel = new JLabel();
        totalLabel.setFont(AppTheme.FONT_BODY);
        totalLabel.setForeground(AppTheme.TEXT_MUTED);

        toolbar.add(btnRefresh);
        toolbar.add(Box.createHorizontalStrut(20));
        toolbar.add(totalLabel);

        // ---- Report display (JTextArea in JScrollPane) ----
        // CONCEPT: JTextArea -- multi-line read-only text display
        // setFont(FONT_MONO) uses a monospace font so columns align perfectly
        reportArea = new JTextArea();
        reportArea.setFont(AppTheme.FONT_MONO);
        reportArea.setEditable(false);
        reportArea.setBackground(new Color(22, 30, 46));    // Dark code-editor style
        reportArea.setForeground(new Color(180, 220, 255)); // Light blue text
        reportArea.setCaretColor(Color.WHITE);
        reportArea.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        reportArea.setLineWrap(false); // Don't wrap -- preserve column alignment

        JScrollPane scroll = new JScrollPane(reportArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(50, 70, 100), 1));

        body.add(toolbar, BorderLayout.NORTH);
        body.add(scroll,  BorderLayout.CENTER);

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
        reportArea.setCaretPosition(0); // Scroll to top

        int count = manager.getShipmentCount();
        totalLabel.setText("Active shipments: " + count
            + "   |   Total ever created: " + models.Shipment.getTotalShipmentsCreated());
    }
}
