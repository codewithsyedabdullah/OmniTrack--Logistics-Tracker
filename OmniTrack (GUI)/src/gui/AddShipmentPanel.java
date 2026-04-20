package gui;

import models.AirShipment;
import models.GroundShipment;
import models.Shipment;
import services.LogisticsManager;
import exceptions.InvalidWeightException;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;

// ============================================================
// CONCEPT: INHERITANCE -- AddShipmentPanel EXTENDS JPanel
//
// This panel demonstrates the most Java concepts in one place:
//   - WRAPPER CLASSES: Double.parseDouble() for weight/distance
//   - CUSTOM EXCEPTIONS: try-catch for InvalidWeightException
//   - POLYMORPHISM: creates AirShipment or GroundShipment object
//     then stores it as Shipment (base type) reference
//   - STATIC VARIABLE: reads Shipment.getTotalShipmentsCreated()
//     to generate the next unique tracking ID
//   - EVENT-DRIVEN PROGRAMMING: ActionListener on radio buttons
//     to show/hide type-specific form fields (CardLayout)
// ============================================================
public class AddShipmentPanel extends JPanel {

    private final LogisticsManager manager;
    private final MainWindow       mainWindow;

    // --- Common form fields ---
    private JTextField txtSender, txtReceiver, txtDest, txtDate, txtWeight;

    // --- Air-specific fields ---
    private JTextField txtFlight;
    private JComboBox<String> cboPriority;

    // --- Ground-specific fields ---
    private JTextField txtPlate, txtDistance;
    private JCheckBox chkFragile;

    // --- Type selection ---
    private JRadioButton rbAir, rbGround;

    // CardLayout to swap Air/Ground specific fields
    private CardLayout   typeCardLayout;
    private JPanel       typeCardPanel;

    private static final String TYPE_AIR    = "AIR";
    private static final String TYPE_GROUND = "GND";

    public AddShipmentPanel(LogisticsManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;

        setLayout(new BorderLayout());
        setBackground(AppTheme.CONTENT_BG);

        add(AppTheme.createPanelHeader("  Add New Shipment"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
    }

    // ============================================================
    // METHOD: buildForm -- assembles the input form
    // Uses GridBagLayout for precise label + field alignment.
    //
    // CONCEPT: GridBagLayout -- the most flexible Swing layout.
    // Each component gets a GridBagConstraints object specifying:
    //   gridx/gridy = column/row position
    //   weightx     = how much horizontal space it takes
    //   fill        = whether it stretches to fill its cell
    //   insets      = padding around the component
    // ============================================================
    private JScrollPane buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // ---- Section: Shipment Type (Radio Buttons) ----
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        form.add(sectionLabel("Shipment Type"), gbc);
        row++;

        rbAir    = new JRadioButton("Air Shipment  (faster, costlier)");
        rbGround = new JRadioButton("Ground Shipment  (distance-based)");
        rbAir.setFont(AppTheme.FONT_BODY);    rbAir.setBackground(AppTheme.CARD_BG);
        rbGround.setFont(AppTheme.FONT_BODY); rbGround.setBackground(AppTheme.CARD_BG);
        rbAir.setSelected(true);

        // CONCEPT: ButtonGroup -- ensures only ONE radio can be selected at a time
        ButtonGroup group = new ButtonGroup();
        group.add(rbAir);
        group.add(rbGround);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        radioPanel.setBackground(AppTheme.CARD_BG);
        radioPanel.add(rbAir);
        radioPanel.add(rbGround);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        form.add(radioPanel, gbc);
        row++;

        // ---- Section: Common Fields ----
        gbc.gridwidth = 2;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(sectionLabel("Common Details"), gbc);
        row++;
        gbc.gridwidth = 1;

        txtSender   = AppTheme.inputField();
        txtReceiver = AppTheme.inputField();
        txtDest     = AppTheme.inputField();
        txtDate     = AppTheme.inputField(); txtDate.setText("2025-01-15");
        txtWeight   = AppTheme.inputField(); txtWeight.setToolTipText("e.g. 5.5");

        addFormRow(form, gbc, row++, "Sender Name:",      txtSender);
        addFormRow(form, gbc, row++, "Receiver Name:",    txtReceiver);
        addFormRow(form, gbc, row++, "Destination City:", txtDest);
        addFormRow(form, gbc, row++, "Date (YYYY-MM-DD):", txtDate);
        addFormRow(form, gbc, row++, "Weight (kg):",      txtWeight);

        // ---- Section: Type-Specific Fields (CardLayout) ----
        gbc.gridwidth = 2;
        gbc.gridx = 0; gbc.gridy = row;
        form.add(sectionLabel("Type-Specific Details"), gbc);
        row++;

        // CONCEPT: CardLayout used inside the form to swap Air/Ground fields
        typeCardLayout = new CardLayout();
        typeCardPanel  = new JPanel(typeCardLayout);
        typeCardPanel.setBackground(AppTheme.CARD_BG);
        typeCardPanel.add(buildAirFields(),    TYPE_AIR);
        typeCardPanel.add(buildGroundFields(), TYPE_GROUND);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        form.add(typeCardPanel, gbc);
        row++;

        // ---- Radio button listeners to switch type-specific card ----
        // CONCEPT: LAMBDA as ActionListener
        rbAir.addActionListener(e    -> typeCardLayout.show(typeCardPanel, TYPE_AIR));
        rbGround.addActionListener(e -> typeCardLayout.show(typeCardPanel, TYPE_GROUND));

        // ---- Submit Button ----
        JButton btnAdd = AppTheme.accentButton("Add Shipment");
        btnAdd.setPreferredSize(new Dimension(200, 42));
        btnAdd.setFont(AppTheme.FONT_PANEL_HEAD);
        btnAdd.addActionListener(e -> handleSubmit());

        JButton btnClear = new JButton("Clear Form");
        btnClear.setFont(AppTheme.FONT_BODY);
        btnClear.setPreferredSize(new Dimension(130, 42));
        btnClear.addActionListener(e -> clearForm());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setBackground(AppTheme.CARD_BG);
        btnPanel.add(btnAdd);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        form.add(btnPanel, gbc);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scroll.getViewport().setBackground(AppTheme.CARD_BG);
        return scroll;
    }

    // ---- Air-specific input sub-panel ----
    private JPanel buildAirFields() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppTheme.CARD_BG);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        txtFlight   = AppTheme.inputField();
        cboPriority = new JComboBox<>(new String[]{"STANDARD", "EXPRESS"});
        cboPriority.setFont(AppTheme.FONT_BODY);

        addFormRow(p, g, 0, "Flight Number:", txtFlight);
        addFormRow(p, g, 1, "Priority Level:", cboPriority);
        return p;
    }

    // ---- Ground-specific input sub-panel ----
    private JPanel buildGroundFields() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppTheme.CARD_BG);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        txtPlate    = AppTheme.inputField();
        txtDistance = AppTheme.inputField(); txtDistance.setToolTipText("e.g. 350.0");
        chkFragile  = new JCheckBox("Mark as Fragile (+$15 surcharge)");
        chkFragile.setFont(AppTheme.FONT_BODY);
        chkFragile.setBackground(AppTheme.CARD_BG);

        addFormRow(p, g, 0, "Vehicle Plate:", txtPlate);
        addFormRow(p, g, 1, "Distance (km):", txtDistance);

        g.gridx = 1; g.gridy = 2;
        p.add(chkFragile, g);
        return p;
    }

    // ============================================================
    // METHOD: handleSubmit
    // Reads all form fields, validates, and creates the right subclass.
    //
    // CONCEPT: WRAPPER CLASSES -- Double.parseDouble() converts String to double
    // CONCEPT: CUSTOM EXCEPTION (try-catch) -- InvalidWeightException
    // CONCEPT: POLYMORPHISM -- stores AirShipment/GroundShipment as Shipment
    // CONCEPT: STATIC VARIABLE -- getTotalShipmentsCreated() for ID generation
    // ============================================================
    private void handleSubmit() {
        try {
            // --- Read common fields ---
            String sender   = txtSender.getText().trim();
            String receiver = txtReceiver.getText().trim();
            String dest     = txtDest.getText().trim();
            String date     = txtDate.getText().trim();

            // Validate required fields are not empty
            if (sender.isEmpty() || receiver.isEmpty() || dest.isEmpty() || date.isEmpty()) {
                showError("All fields are required. Please fill in every field.");
                return;
            }

            // CONCEPT: WRAPPER CLASS -- Double.parseDouble() parses String to double
            // Throws NumberFormatException if user typed letters instead of a number
            double weight = Double.parseDouble(txtWeight.getText().trim());

            // CONCEPT: STATIC VAR -- generate next tracking ID number
            int nextNum = Shipment.getTotalShipmentsCreated() + 1;

            Shipment newShipment;

            // CONCEPT: if-else -- choose subclass based on radio selection
            if (rbAir.isSelected()) {
                String flight   = txtFlight.getText().trim();
                String priority = (String) cboPriority.getSelectedItem();
                String trackId  = "AIR-" + String.format("%04d", nextNum);

                if (flight.isEmpty()) { showError("Please enter a flight number."); return; }

                // CONCEPT: OBJECT CREATION of AirShipment subclass
                // CONCEPT: POLYMORPHISM -- assigned to base type Shipment
                newShipment = new AirShipment(trackId, sender, receiver, dest, weight, date, flight, priority);

            } else {
                String plate    = txtPlate.getText().trim();
                // CONCEPT: WRAPPER CLASS again
                double distance = Double.parseDouble(txtDistance.getText().trim());
                boolean fragile = chkFragile.isSelected();
                String trackId  = "GND-" + String.format("%04d", nextNum);

                if (plate.isEmpty()) { showError("Please enter the vehicle plate."); return; }

                // CONCEPT: OBJECT CREATION of GroundShipment subclass
                newShipment = new GroundShipment(trackId, sender, receiver, dest, weight, date, plate, distance, fragile);
            }

            manager.addShipment(newShipment);
            mainWindow.updateStatus("Shipment [" + newShipment.getTrackingId() + "] added successfully!");
            JOptionPane.showMessageDialog(this,
                "Shipment added!\nTracking ID: " + newShipment.getTrackingId() +
                "\nCost: $" + String.format("%.2f", newShipment.calculateShippingCost()),
                "Success", JOptionPane.INFORMATION_MESSAGE);

            clearForm();
            mainWindow.showCard(MainWindow.CARD_VIEW); // Switch to View to see new entry

        } catch (NumberFormatException ex) {
            // CONCEPT: NumberFormatException -- thrown by Double.parseDouble()
            showError("Invalid number format.\nWeight and Distance must be numbers (e.g., 12.5).");

        } catch (InvalidWeightException ex) {
            // CONCEPT: CUSTOM EXCEPTION -- our own exception, caught here
            showError("Validation Error:\n" + ex.getMessage());
        }
    }

    // Clears all form fields back to empty/defaults
    private void clearForm() {
        txtSender.setText("");   txtReceiver.setText(""); txtDest.setText("");
        txtDate.setText("2025-01-15"); txtWeight.setText("");
        txtFlight.setText("");   txtPlate.setText(""); txtDistance.setText("");
        chkFragile.setSelected(false);
        rbAir.setSelected(true);
        typeCardLayout.show(typeCardPanel, TYPE_AIR);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    // ---- Reusable helper: adds a label + field pair in one row ----
    private void addFormRow(JPanel p, GridBagConstraints g, int row, String labelText, JComponent field) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(AppTheme.FONT_LABEL);
        lbl.setForeground(AppTheme.TEXT_DARK);

        g.gridx = 0; g.gridy = row; g.weightx = 0;
        p.add(lbl, g);

        g.gridx = 1; g.gridy = row; g.weightx = 1.0;
        p.add(field, g);
    }

    // Styled section title label
    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.FONT_LABEL);
        lbl.setForeground(AppTheme.ACCENT);
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.ACCENT));
        return lbl;
    }
}
