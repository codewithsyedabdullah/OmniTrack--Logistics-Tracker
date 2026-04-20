package gui;

import services.LogisticsManager;

import javax.swing.*;
import java.awt.*;

// ============================================================
// CONCEPT: INHERITANCE -- UpdateStatusPanel EXTENDS JPanel
//
// Demonstrates:
//   - JComboBox (dropdown) for selecting from fixed options
//   - boolean RETURN TYPE from updateShipmentStatus()
//   - Setter method (setStatus) respecting Encapsulation
//   - Dynamic UI feedback (colored result label)
// ============================================================
public class UpdateStatusPanel extends JPanel {

    private final LogisticsManager manager;
    private final MainWindow       mainWindow;

    private JTextField    txtId;
    private JComboBox<String> cboStatus;
    private JLabel        lblResult;

    // CONCEPT: STATIC FINAL -- the valid status options
    private static final String[] STATUS_OPTIONS = {"Pending", "In Transit", "Delivered"};

    public UpdateStatusPanel(LogisticsManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout());
        setBackground(AppTheme.CONTENT_BG);

        add(AppTheme.createPanelHeader("  Update Shipment Status"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(AppTheme.CONTENT_BG);
        body.setBorder(BorderFactory.createEmptyBorder(30, 60, 20, 60));

        // ---- Card ----
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(AppTheme.CARD_BG);
        card.setBorder(AppTheme.cardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(10, 10, 10, 10);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.anchor  = GridBagConstraints.WEST;

        // --- Row 0: Tracking ID ---
        JLabel lblId = new JLabel("Tracking ID:");
        lblId.setFont(AppTheme.FONT_LABEL);
        lblId.setForeground(AppTheme.TEXT_DARK);

        txtId = AppTheme.inputField();
        txtId.setPreferredSize(new Dimension(300, 34));
        txtId.setToolTipText("e.g. AIR-0001 or GND-0002");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        card.add(lblId, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        card.add(txtId, gbc);

        // --- Row 1: New Status (JComboBox) ---
        JLabel lblStatus = new JLabel("New Status:");
        lblStatus.setFont(AppTheme.FONT_LABEL);
        lblStatus.setForeground(AppTheme.TEXT_DARK);

        // CONCEPT: JComboBox -- a dropdown menu for selecting one option from a list
        // We pass the STATUS_OPTIONS string array to populate it.
        cboStatus = new JComboBox<>(STATUS_OPTIONS);
        cboStatus.setFont(AppTheme.FONT_BODY);
        cboStatus.setPreferredSize(new Dimension(300, 34));

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        card.add(lblStatus, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        card.add(cboStatus, gbc);

        // --- Row 2: Update Button ---
        JButton btnUpdate = AppTheme.accentButton("Update Status");
        btnUpdate.setPreferredSize(new Dimension(180, 42));
        // CONCEPT: LAMBDA ActionListener
        btnUpdate.addActionListener(e -> handleUpdate());

        gbc.gridx = 1; gbc.gridy = 2;
        card.add(btnUpdate, gbc);

        // --- Row 3: Result label (shown after update attempt) ---
        lblResult = new JLabel(" ");
        lblResult.setFont(AppTheme.FONT_BODY);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        card.add(lblResult, gbc);

        // ---- Info tip below card ----
        JLabel tip = new JLabel("Tip: Status flow is  Pending  →  In Transit  →  Delivered");
        tip.setFont(AppTheme.FONT_SMALL);
        tip.setForeground(AppTheme.TEXT_MUTED);
        tip.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.setMaximumSize(new Dimension(700, 280));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(card);
        body.add(Box.createVerticalStrut(14));
        body.add(tip);

        return body;
    }

    // ============================================================
    // METHOD: handleUpdate
    //
    // CONCEPT: RETURN TYPE boolean from updateShipmentStatus()
    //   true  = shipment found and updated
    //   false = no shipment with that ID exists
    //
    // CONCEPT: getSelectedItem() on JComboBox returns Object; we cast to String
    // CONCEPT: Dynamic color feedback for success/failure
    // ============================================================
    private void handleUpdate() {
        String id        = txtId.getText().trim();
        String newStatus = (String) cboStatus.getSelectedItem(); // Cast Object → String

        if (id.isEmpty()) {
            lblResult.setForeground(AppTheme.STATUS_PENDING);
            lblResult.setText("Please enter a Tracking ID first.");
            return;
        }

        // CONCEPT: boolean RETURN TYPE -- tells us if update succeeded
        boolean success = manager.updateShipmentStatus(id, newStatus);

        if (success) {
            // Green feedback for success
            lblResult.setForeground(AppTheme.STATUS_DELIVERED);
            lblResult.setText("Status updated to '" + newStatus + "' for shipment: " + id.toUpperCase());
            mainWindow.updateStatus("Status updated: [" + id.toUpperCase() + "] → " + newStatus);
            txtId.setText(""); // Clear field after success
        } else {
            // Orange/warning feedback for not found
            lblResult.setForeground(AppTheme.STATUS_PENDING);
            lblResult.setText("Shipment '" + id + "' not found. Check the Tracking ID.");
        }
    }
}
