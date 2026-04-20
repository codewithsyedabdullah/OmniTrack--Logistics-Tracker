package gui;

import services.LogisticsManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// ============================================================
// CONCEPT: INHERITANCE -- MainWindow EXTENDS JFrame
// By extending JFrame, MainWindow IS a window. We get all window
// functionality (title bar, minimize/close buttons, resize) for free.
// We only override/add the things specific to OmniTrack.
//
// CONCEPT: ENCAPSULATION -- private fields for all child panels
// and the shared LogisticsManager reference. External code only
// calls showCard() and updateStatus().
// ============================================================
public class MainWindow extends JFrame {

    // CONCEPT: ENCAPSULATION -- all fields are private
    private final LogisticsManager manager;
    private CardLayout cardLayout;       // Controls which panel is visible
    private JPanel    contentArea;       // The right-side content region
    private JLabel    statusLabel;       // Bottom status bar message
    private JLabel    countLabel;        // Bottom shipment count

    // CONCEPT: STATIC FINAL STRINGS -- constants for CardLayout panel names
    // Using constants prevents typos (e.g., "VIW" vs "VIEW")
    public static final String CARD_VIEW   = "VIEW";
    public static final String CARD_ADD    = "ADD";
    public static final String CARD_SEARCH = "SEARCH";
    public static final String CARD_UPDATE = "UPDATE";
    public static final String CARD_REPORT = "REPORT";

    // Panel references -- kept so we can call refresh() on them
    private ViewShipmentsPanel viewPanel;
    private AddShipmentPanel   addPanel;
    private SearchPanel        searchPanel;
    private UpdateStatusPanel  updatePanel;
    private ReportPanel        reportPanel;

    // ============================================================
    // CONCEPT: CONSTRUCTOR -- sets up the entire window
    // Calls super() implicitly (JFrame no-arg constructor).
    // ============================================================
    public MainWindow() {
        // CONCEPT: OBJECT CREATION of service layer
        // LogisticsManager constructor loads logistics.dat automatically
        manager = new LogisticsManager();

        // --- JFrame configuration ---
        setTitle("OmniTrack: Logistics Tracker  v1.0");
        setSize(AppTheme.WINDOW_WIDTH, AppTheme.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // We handle close ourselves
        setLocationRelativeTo(null); // Center on screen

        // CONCEPT: LAYOUT MANAGER -- BorderLayout divides window into 5 zones
        // We only use WEST (sidebar), CENTER (content), SOUTH (status bar)
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppTheme.CONTENT_BG);

        // Build and add each region
        add(buildSidebar(),     BorderLayout.WEST);
        add(buildContentArea(), BorderLayout.CENTER);
        add(buildStatusBar(),   BorderLayout.SOUTH);

        // ============================================================
        // CONCEPT: ANONYMOUS INNER CLASS (WindowAdapter)
        // WindowAdapter is an abstract class implementing WindowListener.
        // We override only the method we care about (windowClosing).
        // ============================================================
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // CONCEPT: if-else via JOptionPane dialog
                int choice = JOptionPane.showConfirmDialog(
                    MainWindow.this,
                    "Save all shipment data before closing?",
                    "Exit OmniTrack",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );

                if (choice == JOptionPane.YES_OPTION) {
                    manager.saveToFile();
                    System.exit(0);
                } else if (choice == JOptionPane.NO_OPTION) {
                    System.exit(0);
                }
                // CANCEL: do nothing -- keep the window open
            }
        });

        // Show the View All panel by default when window opens
        showCard(CARD_VIEW);
        updateStatus("Welcome to OmniTrack! Data loaded from logistics.dat");
    }

    // ============================================================
    // METHOD: buildSidebar
    // Creates the dark left sidebar with the logo and nav buttons.
    //
    // CONCEPT: BoxLayout(Y_AXIS) -- stacks components top-to-bottom
    // Box.createVerticalStrut(n) -- adds rigid n-pixel spacing
    // Box.createVerticalGlue()   -- expands to fill remaining space
    //   (pushes Save button to the bottom of the sidebar)
    // ============================================================
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(AppTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // --- Logo panel at top of sidebar ---
        JPanel logoArea = new JPanel();
        logoArea.setBackground(AppTheme.ACCENT_DARK);
        logoArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        logoArea.setPreferredSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 90));
        logoArea.setLayout(new BoxLayout(logoArea, BoxLayout.Y_AXIS));
        logoArea.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));

        JLabel title = new JLabel("OmniTrack");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_LIGHT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Logistics Tracker");
        subtitle.setFont(AppTheme.FONT_SUBTITLE);
        subtitle.setForeground(AppTheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoArea.add(title);
        logoArea.add(Box.createVerticalStrut(2));
        logoArea.add(subtitle);

        // --- Nav buttons (each calls showCard with a card name) ---
        JButton btnView   = makeNavBtn("  = View All Shipments",   CARD_VIEW);
        JButton btnAdd    = makeNavBtn("  + Add New Shipment",      CARD_ADD);
        JButton btnSearch = makeNavBtn("  ? Search by ID",          CARD_SEARCH);
        JButton btnUpdate = makeNavBtn("  ~ Update Status",         CARD_UPDATE);
        JButton btnReport = makeNavBtn("  % Summary Report",        CARD_REPORT);

        // --- Save button pinned to the bottom via glue ---
        JButton btnSave = makeNavBtn("  [S] Save Data Now", null);
        btnSave.addActionListener(e -> {
            manager.saveToFile();
            updateStatus("Data saved to logistics.dat successfully.");
            JOptionPane.showMessageDialog(this,
                "All " + manager.getShipmentCount() + " shipment(s) saved.",
                "Saved", JOptionPane.INFORMATION_MESSAGE);
        });

        sidebar.add(logoArea);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnView);
        sidebar.add(btnAdd);
        sidebar.add(btnSearch);
        sidebar.add(btnUpdate);
        sidebar.add(btnReport);
        sidebar.add(Box.createVerticalGlue()); // pushes btnSave to bottom
        sidebar.add(btnSave);
        sidebar.add(Box.createVerticalStrut(12));

        return sidebar;
    }

    // ============================================================
    // METHOD: buildContentArea
    // Creates the right-side panel with CardLayout.
    //
    // CONCEPT: CardLayout -- shows ONE panel at a time from a stack.
    // Like a deck of cards: only the top one is visible.
    // Calling cardLayout.show(parent, name) flips to that card.
    // ============================================================
    private JPanel buildContentArea() {
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(AppTheme.CONTENT_BG);

        // CONCEPT: OBJECT CREATION -- each panel gets manager reference
        viewPanel   = new ViewShipmentsPanel(manager, this);
        addPanel    = new AddShipmentPanel(manager, this);
        searchPanel = new SearchPanel(manager);
        updatePanel = new UpdateStatusPanel(manager, this);
        reportPanel = new ReportPanel(manager);

        // Add each panel to CardLayout with a name key
        contentArea.add(viewPanel,   CARD_VIEW);
        contentArea.add(addPanel,    CARD_ADD);
        contentArea.add(searchPanel, CARD_SEARCH);
        contentArea.add(updatePanel, CARD_UPDATE);
        contentArea.add(reportPanel, CARD_REPORT);

        return contentArea;
    }

    // ============================================================
    // METHOD: buildStatusBar
    // Creates the thin dark bar at the very bottom of the window.
    // ============================================================
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(AppTheme.STATUS_BAR_BG);
        bar.setPreferredSize(new Dimension(0, 28));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        statusLabel = new JLabel("Initializing...");
        statusLabel.setFont(AppTheme.FONT_SMALL);
        statusLabel.setForeground(AppTheme.TEXT_LIGHT);

        countLabel = new JLabel("OmniTrack v1.0");
        countLabel.setFont(AppTheme.FONT_SMALL);
        countLabel.setForeground(AppTheme.TEXT_MUTED);

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(countLabel,  BorderLayout.EAST);
        return bar;
    }

    // ============================================================
    // PUBLIC METHODS -- called by child panels to trigger actions
    // ============================================================

    // Switches the visible card in the CardLayout content area
    public void showCard(String cardName) {
        cardLayout.show(contentArea, cardName);
        // Refresh the target panel when shown so data is up-to-date
        switch (cardName) {
            case CARD_VIEW:   viewPanel.refresh();   break;
            case CARD_REPORT: reportPanel.refresh(); break;
        }
    }

    // Updates the bottom status bar message
    public void updateStatus(String message) {
        statusLabel.setText(message);
        countLabel.setText("Total Shipments: " + manager.getShipmentCount() + "  |  v1.0");
    }

    // Returns the shared service layer (used by panels after add/update)
    public LogisticsManager getManager() { return manager; }

    // ============================================================
    // PRIVATE HELPER: makeNavBtn
    // Creates a consistently styled sidebar navigation button.
    //
    // CONCEPT: MouseAdapter (Anonymous Inner Class)
    // We add hover highlighting by overriding mouseEntered/mouseExited.
    // MouseAdapter provides empty implementations for all mouse events
    // so we only override the two we need.
    // ============================================================
    private JButton makeNavBtn(String label, String cardName) {
        JButton btn = new JButton(label);
        btn.setFont(AppTheme.FONT_NAV_BTN);
        btn.setForeground(AppTheme.TEXT_LIGHT);
        btn.setBackground(AppTheme.SIDEBAR_BTN);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 8));

        // CONCEPT: ANONYMOUS INNER CLASS -- MouseAdapter for hover effect
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(AppTheme.ACCENT); }
            @Override
            public void mouseExited(MouseEvent e)  { btn.setBackground(AppTheme.SIDEBAR_BTN); }
        });

        // CONCEPT: LAMBDA -- action listener; only wire up if cardName given
        if (cardName != null) {
            btn.addActionListener(e -> showCard(cardName));
        }

        return btn;
    }
}
