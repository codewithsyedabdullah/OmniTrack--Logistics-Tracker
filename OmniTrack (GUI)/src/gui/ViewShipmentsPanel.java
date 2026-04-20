package gui;

import models.Shipment;
import services.LogisticsManager;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;

// ============================================================
// CONCEPT: INHERITANCE -- ViewShipmentsPanel EXTENDS JPanel
// We extend JPanel so this can be placed inside any container
// (specifically the CardLayout in MainWindow).
//
// This panel demonstrates:
//   - JTable + DefaultTableModel (displaying ArrayList data in rows)
//   - Custom TableCellRenderer (color-coding the Status column)
//   - POLYMORPHISM: calling getClass().getSimpleName() on Shipment
//     objects returns "AirShipment" or "GroundShipment" at runtime
// ============================================================
public class ViewShipmentsPanel extends JPanel {

    // CONCEPT: ENCAPSULATION -- private references to data and UI
    private final LogisticsManager manager;
    private final MainWindow       mainWindow;

    // JTable requires a DefaultTableModel as its data source
    private DefaultTableModel tableModel;
    private JTable            table;
    private JLabel            countLabel;

    // Column headers for the table
    private static final String[] COLUMNS = {
        "#", "Tracking ID", "Type", "Sender", "Receiver",
        "Destination", "Weight (kg)", "Status", "Cost ($)"
    };

    // ============================================================
    // CONCEPT: CONSTRUCTOR with parameters
    // ============================================================
    public ViewShipmentsPanel(LogisticsManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;

        // CONCEPT: LAYOUT MANAGER -- BorderLayout for this panel
        setLayout(new BorderLayout());
        setBackground(AppTheme.CONTENT_BG);

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildToolbar(), BorderLayout.SOUTH);
    }

    // ---- HEADER BAR ----
    private JPanel buildHeader() {
        JPanel header = AppTheme.createPanelHeader("  View All Shipments");
        countLabel = new JLabel("Loading...");
        countLabel.setFont(AppTheme.FONT_BODY);
        countLabel.setForeground(AppTheme.TEXT_MUTED);
        countLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        header.setLayout(new BorderLayout());
        JLabel title = new JLabel("  View All Shipments");
        title.setFont(AppTheme.FONT_PANEL_HEAD);
        title.setForeground(AppTheme.TEXT_LIGHT);
        header.add(title,      BorderLayout.WEST);
        header.add(countLabel, BorderLayout.EAST);
        header.setPreferredSize(new Dimension(0, 55));
        return header;
    }

    // ---- JTABLE ----
    private JScrollPane buildTable() {
        // CONCEPT: DefaultTableModel -- holds the table data as a 2D Object array
        // The 'false' in the anonymous override makes all cells NON-EDITABLE
        // (user cannot click and edit values in-place).
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // Read-only table
            }
        };

        table = new JTable(tableModel);
        table.setFont(AppTheme.FONT_BODY);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(200, 220, 255));
        table.setSelectionForeground(AppTheme.TEXT_DARK);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        // Style the header row
        JTableHeader headerRow = table.getTableHeader();
        headerRow.setFont(AppTheme.FONT_LABEL);
        headerRow.setBackground(AppTheme.TABLE_HEADER);
        headerRow.setForeground(AppTheme.TEXT_LIGHT);
        headerRow.setPreferredSize(new Dimension(0, 36));
        headerRow.setReorderingAllowed(false);

        // Set column widths
        int[] widths = { 40, 100, 110, 120, 120, 120, 85, 95, 85 };
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // ============================================================
        // CONCEPT: CUSTOM TableCellRenderer (Anonymous Inner Class)
        // A renderer controls how each cell looks when drawn on screen.
        // We override getTableCellRendererComponent() to:
        //   1. Alternate row background colors (stripe effect)
        //   2. Color the "Status" column (col 7) based on its value
        // ============================================================
        DefaultTableCellRenderer stripeRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {

                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);

                // CONCEPT: if-else for alternating row colors
                if (!isSelected) {
                    // CONCEPT: TERNARY OPERATOR -- even rows = white, odd rows = light blue
                    setBackground(row % 2 == 0 ? AppTheme.TABLE_EVEN_ROW : AppTheme.TABLE_ODD_ROW);
                    setForeground(AppTheme.TEXT_DARK);
                }

                // CONCEPT: SWITCH on column index -- color-code the Status column
                if (col == 7 && value != null) {
                    String status = value.toString();
                    switch (status) {
                        case "Pending":
                            setForeground(AppTheme.STATUS_PENDING);
                            setFont(AppTheme.FONT_LABEL);
                            break;
                        case "In Transit":
                            setForeground(AppTheme.STATUS_TRANSIT);
                            setFont(AppTheme.FONT_LABEL);
                            break;
                        case "Delivered":
                            setForeground(AppTheme.STATUS_DELIVERED);
                            setFont(AppTheme.FONT_LABEL);
                            break;
                        default:
                            setFont(AppTheme.FONT_BODY);
                    }
                } else {
                    setFont(AppTheme.FONT_BODY);
                }

                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(col == 0 || col == 6 || col == 8
                    ? SwingConstants.CENTER : SwingConstants.LEFT);
                return this;
            }
        };

        // Apply the custom renderer to ALL columns
        for (int i = 0; i < COLUMNS.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(stripeRenderer);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        scroll.getViewport().setBackground(AppTheme.CONTENT_BG);
        return scroll;
    }

    // ---- TOOLBAR (Refresh + Sort) ----
    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(AppTheme.CONTENT_BG);
        bar.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));

        JButton btnRefresh = AppTheme.accentButton("Refresh");
        JButton btnSort    = AppTheme.accentButton("Sort by Weight");

        // CONCEPT: LAMBDA ACTION LISTENER
        btnRefresh.addActionListener(e -> refresh());

        btnSort.addActionListener(e -> {
            // CONCEPT: LAMBDA used inside sortByWeight() in manager
            manager.sortByWeight();
            refresh();
            mainWindow.updateStatus("Shipments sorted by weight (lightest first).");
        });

        bar.add(btnRefresh);
        bar.add(btnSort);
        return bar;
    }

    // ============================================================
    // METHOD: refresh()
    // Called every time this panel becomes visible (from MainWindow.showCard)
    // and after any add/update operation.
    //
    // CONCEPT: FOR-EACH LOOP -- iterates ArrayList<Shipment> and
    // adds each row to the DefaultTableModel.
    // CONCEPT: POLYMORPHISM -- getClass().getSimpleName() returns the
    // actual subclass name ("AirShipment"/"GroundShipment") at runtime.
    // ============================================================
    public void refresh() {
        // Clear all current rows
        tableModel.setRowCount(0);

        // CONCEPT: getAllShipments() returns defensive copy of ArrayList
        ArrayList<Shipment> all = manager.getAllShipments();

        // CONCEPT: for loop with index -- we need the row number too
        for (int i = 0; i < all.size(); i++) {
            Shipment s = all.get(i);

            // CONCEPT: POLYMORPHISM -- s.calculateShippingCost() calls
            // the overridden version in AirShipment or GroundShipment
            Object[] row = {
                i + 1,
                s.getTrackingId(),
                s.getClass().getSimpleName().replace("Shipment", ""), // "Air" or "Ground"
                s.getSenderName(),
                s.getReceiverName(),
                s.getDestination(),
                String.format("%.2f", s.getWeightKg()),
                s.getStatus(),
                String.format("%.2f", s.calculateShippingCost())
            };
            tableModel.addRow(row);
        }

        countLabel.setText(all.size() + " shipment(s)   ");
        mainWindow.updateStatus("Showing " + all.size() + " shipment(s).");
    }
}
