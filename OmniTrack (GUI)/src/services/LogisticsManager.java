package services;

import models.*;
import exceptions.*;

import java.io.*;
import java.util.ArrayList;

// ============================================================
// LogisticsManager — GUI version.
// Data is persisted to "logistics.csv" (Comma Separated Values).
// Excel opens CSV files natively as spreadsheets.
//
// COLUMNS in the CSV:
// Type,TrackingId,Sender,Receiver,Destination,Weight,Status,Date,Extra1,Extra2,Extra3
// ============================================================
public class LogisticsManager {

    private ArrayList<Shipment> shipments;
    // CSV files are universally supported and open directly in Excel
    private static final String DATA_FILE = "logistics.csv";

    public LogisticsManager() {
        shipments = loadFromCsv();
        System.out.println("[System] Loaded " + shipments.size() + " shipment(s) from " + DATA_FILE);
        Shipment.setTotalShipmentsCreated(shipments.size());
    }

    public void addShipment(Shipment shipment) {
        shipments.add(shipment);
    }

    public ArrayList<Shipment> getAllShipments() {
        return new ArrayList<>(shipments);
    }

    public Shipment searchByTrackingId(String trackingId) throws InvalidTrackingIdException {
        if (trackingId == null || trackingId.trim().isEmpty()) {
            throw new InvalidTrackingIdException("Tracking ID cannot be empty!");
        }
        for (Shipment s : shipments) {
            if (s.getTrackingId().equalsIgnoreCase(trackingId.trim())) return s;
        }
        return null;
    }

    public boolean updateShipmentStatus(String trackingId, String newStatus) {
        for (Shipment s : shipments) {
            if (s.getTrackingId().equalsIgnoreCase(trackingId.trim())) {
                s.setStatus(newStatus);
                return true;
            }
        }
        return false;
    }

    public void sortByWeight() {
        shipments.sort((a, b) -> Double.compare(a.getWeightKg(), b.getWeightKg()));
    }

    public String generateSummaryReport() {
        StringBuilder report = new StringBuilder();
        report.append("\n+================================================+\n");
        report.append("|        OmniTrack: Logistics Tracker            |\n");
        report.append("|            SUMMARY REPORT                      |\n");
        report.append("+================================================+\n");
        report.append(String.format("| Total Shipments Created : %-22d|\n", Shipment.getTotalShipmentsCreated()));
        report.append(String.format("| Active Records          : %-22d|\n", shipments.size()));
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
    // SAVE — writes plain text CSV format.
    // ============================================================
    public void saveToFile() {
        System.out.println("[System] Saving " + shipments.size() + " shipment(s) to " + DATA_FILE + " ...");
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            // Write header
            pw.println("Type,TrackingId,Sender,Receiver,Destination,Weight,Status,Date,Extra1,Extra2,Extra3");

            // Write data rows
            for (Shipment s : shipments) {
                StringBuilder row = new StringBuilder();
                row.append(escapeCsv(s.getClass().getSimpleName().replace("Shipment", "").toUpperCase())).append(",");
                row.append(escapeCsv(s.getTrackingId())).append(",");
                row.append(escapeCsv(s.getSenderName())).append(",");
                row.append(escapeCsv(s.getReceiverName())).append(",");
                row.append(escapeCsv(s.getDestination())).append(",");
                row.append(s.getWeightKg()).append(",");
                row.append(escapeCsv(s.getStatus())).append(",");
                row.append(escapeCsv(s.getShipmentDate())).append(",");

                if (s instanceof AirShipment) {
                    AirShipment a = (AirShipment) s;
                    row.append(escapeCsv(a.getFlightNumber())).append(",");
                    row.append(escapeCsv(a.getPriorityLevel())).append(",");
                    row.append(""); // Extra3
                } else {
                    GroundShipment g = (GroundShipment) s;
                    row.append(escapeCsv(g.getVehiclePlate())).append(",");
                    row.append(g.getDistanceKm()).append(",");
                    row.append(g.isFragile() ? "TRUE" : "FALSE");
                }
                pw.println(row.toString());
            }
            System.out.println("[System] Saved to '" + DATA_FILE + "' successfully.");
        } catch (IOException e) {
            System.out.println("[ERROR] Save failed: " + e.getMessage());
        }
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        // If value contains comma, quotes, or newlines, wrap in quotes and escape internal quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // ============================================================
    // LOAD — parses the CSV
    // ============================================================
    private ArrayList<Shipment> loadFromCsv() {
        ArrayList<Shipment> list = new ArrayList<>();
        File f = new File(DATA_FILE);
        if (!f.exists()) {
            System.out.println("[System] No data file found. Starting fresh.");
            return list;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine(); // Read header
            if (line == null) return list;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                // Simple CSV split (assumes no commas inside data for this basic app)
                String[] parts = line.split(",", -1);
                if (parts.length < 11) continue;

                String type      = parts[0].replace("\"", "");
                String trackId   = parts[1].replace("\"", "");
                String sender    = parts[2].replace("\"", "");
                String receiver  = parts[3].replace("\"", "");
                String dest      = parts[4].replace("\"", "");
                double weight    = Double.parseDouble(parts[5]);
                String status    = parts[6].replace("\"", "");
                String date      = parts[7].replace("\"", "");
                String extra1    = parts[8].replace("\"", "");
                String extra2    = parts[9].replace("\"", "");
                String extra3    = parts[10].replace("\"", "");

                Shipment s;
                if ("AIR".equals(type)) {
                    s = new AirShipment(trackId, sender, receiver, dest, weight, date, extra1, extra2);
                } else {
                    double dist   = Double.parseDouble(extra2.isEmpty() ? "1" : extra2);
                    boolean frag  = "TRUE".equalsIgnoreCase(extra3);
                    s = new GroundShipment(trackId, sender, receiver, dest, weight, date, extra1, dist, frag);
                }
                s.setStatus(status);
                list.add(s);
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Load failed: " + e.getMessage());
        }
        return list;
    }
}
