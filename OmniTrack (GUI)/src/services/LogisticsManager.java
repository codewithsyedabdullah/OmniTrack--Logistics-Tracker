package services;

import models.Shipment;
import exceptions.InvalidTrackingIdException;

import java.io.*;
import java.util.ArrayList;

// ============================================================
// LogisticsManager for the GUI version.
// Identical to the CLI version with ONE addition:
//   getAllShipments() -- returns a copy of the internal list
//   so GUI panels can populate JTable rows without directly
//   accessing the private field (respecting Encapsulation).
// ============================================================
public class LogisticsManager {

    // CONCEPT: ARRAYLIST -- resizable in-memory database
    private ArrayList<Shipment> shipments;
    private static final String DATA_FILE = "logistics.dat";

    // CONCEPT: CONSTRUCTOR -- loads saved data on startup
    public LogisticsManager() {
        shipments = loadFromFile();
        System.out.println("[System] Loaded " + shipments.size() + " shipment(s).");
        Shipment.setTotalShipmentsCreated(shipments.size());
    }

    // CONCEPT: METHOD -- add to ArrayList
    public void addShipment(Shipment shipment) {
        shipments.add(shipment);
    }

    // ============================================================
    // NEW METHOD for GUI: getAllShipments()
    // Returns a DEFENSIVE COPY of the ArrayList.
    // WHY a copy? So the GUI cannot accidentally modify the internal
    // list directly. The only way to add/remove is via our methods.
    // This is Encapsulation protecting the data.
    // ============================================================
    public ArrayList<Shipment> getAllShipments() {
        // CONCEPT: new ArrayList<>(existing) -- copy constructor
        return new ArrayList<>(shipments);
    }

    // CONCEPT: for loop with index -- traditional loop for search
    public Shipment searchByTrackingId(String trackingId) throws InvalidTrackingIdException {
        if (trackingId == null || trackingId.trim().isEmpty()) {
            throw new InvalidTrackingIdException("Tracking ID cannot be empty!");
        }
        for (int i = 0; i < shipments.size(); i++) {
            if (shipments.get(i).getTrackingId().equalsIgnoreCase(trackingId.trim())) {
                return shipments.get(i);
            }
        }
        return null;
    }

    // CONCEPT: boolean RETURN TYPE -- reports success or failure
    public boolean updateShipmentStatus(String trackingId, String newStatus) {
        for (Shipment s : shipments) {
            if (s.getTrackingId().equalsIgnoreCase(trackingId.trim())) {
                s.setStatus(newStatus);
                return true;
            }
        }
        return false;
    }

    // CONCEPT: LAMBDA EXPRESSION -- sorts ArrayList in one line
    public void sortByWeight() {
        shipments.sort((a, b) -> Double.compare(a.getWeightKg(), b.getWeightKg()));
    }

    // CONCEPT: StringBuilder -- efficient string concatenation for report
    public String generateSummaryReport() {
        StringBuilder report = new StringBuilder();
        report.append("\n+================================================+\n");
        report.append("|        OmniTrack: Logistics Tracker            |\n");
        report.append("|            SUMMARY REPORT                      |\n");
        report.append("+================================================+\n");
        report.append(String.format("| Total Shipments Created : %-22d|\n", Shipment.getTotalShipmentsCreated()));
        report.append(String.format("| Active Records in DB    : %-22d|\n", shipments.size()));
        report.append("+------------------------------------------------+\n");

        double totalRevenue = 0.0;
        for (Shipment s : shipments) {
            report.append(String.format("| %-15s | %-12s | $%-10.2f|\n",
                s.getTrackingId(),
                s.getClass().getSimpleName(),
                s.calculateShippingCost()));
            totalRevenue += s.calculateShippingCost();
        }

        report.append("+------------------------------------------------+\n");
        report.append(String.format("| TOTAL PROJECTED REVENUE : $%-21.2f|\n", totalRevenue));
        report.append("+================================================+\n");
        return report.toString();
    }

    public int getShipmentCount() { return shipments.size(); }

    // ============================================================
    // CONCEPT: OBJECT SERIALIZATION (TRY-WITH-RESOURCES)
    // ObjectOutputStream writes the entire ArrayList to binary file.
    // TRY-WITH-RESOURCES auto-closes the stream even if errors occur.
    // FINALLY block always runs (cleanup confirmation).
    // ============================================================
    public void saveToFile() {
        System.out.println("[System] Saving " + shipments.size() + " shipment(s)...");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(shipments);
            System.out.println("[System] Saved to '" + DATA_FILE + "' successfully.");
        } catch (IOException e) {
            System.out.println("[ERROR] Save failed: " + e.getMessage());
        } finally {
            System.out.println("[System] Save operation complete.");
        }
    }

    // ============================================================
    // CONCEPT: OBJECT DESERIALIZATION
    // ObjectInputStream reads the binary file back into memory.
    // If file doesn't exist (first run), returns empty ArrayList.
    // ============================================================
    @SuppressWarnings("unchecked")
    private ArrayList<Shipment> loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) {
            System.out.println("[System] No data file. Starting fresh.");
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            return (ArrayList<Shipment>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[ERROR] Load failed: " + e.getMessage());
        }
        return new ArrayList<>();
    }
}
