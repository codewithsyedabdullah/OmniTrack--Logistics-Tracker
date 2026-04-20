package services;

import models.Shipment;
import exceptions.InvalidTrackingIdException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// ============================================================
// CONCEPT: SERVICE CLASS / SEPARATION OF CONCERNS
// The LogisticsManager handles ALL business logic:
//   - Storing shipments in an ArrayList
//   - Searching, sorting
//   - Loading from and saving to a file
//
// WHY SEPARATE THIS FROM Main.java?
// Main.java should ONLY handle user input/output (the UI layer).
// The service class handles the DATA layer. This is called the
// "Separation of Concerns" design principle and makes code:
//   1. Easier to test
//   2. Easier to modify
//   3. Easier to read and understand
// ============================================================
public class LogisticsManager {

    // ============================================================
    // CONCEPT: ARRAYLIST -- Dynamic In-Memory "Database"
    // ArrayList<Shipment> is a resizable array. Unlike a regular
    // array (fixed size), ArrayList grows automatically as we add items.
    //
    // We use the generic type <Shipment> so that ONLY Shipment objects
    // (and subclasses) can be stored. This is called "Type Safety."
    //
    // CONCEPT: POLYMORPHISM in Collections
    // Because AirShipment and GroundShipment are both Shipment subclasses,
    // they can both be stored in this ONE ArrayList<Shipment>.
    // ============================================================
    private ArrayList<Shipment> shipments;

    // The filename used for serializing (saving) our ArrayList to disk
    private static final String DATA_FILE = "logistics.dat";

    // ============================================================
    // CONCEPT: CONSTRUCTOR
    // When LogisticsManager is created, it immediately tries to load
    // existing shipment data from the file. If no file exists yet,
    // it starts with an empty ArrayList.
    // ============================================================
    public LogisticsManager() {
        // Try to load existing data; if that fails, start fresh
        shipments = loadFromFile();
        System.out.println("  [System] Loaded " + shipments.size() + " existing shipment(s) from storage.");

        // CONCEPT: STATIC VARIABLE -- Restore the global counter to match
        // the number of shipments we loaded, so tracking IDs don't reset.
        Shipment.setTotalShipmentsCreated(shipments.size());
    }

    // ============================================================
    // METHOD: addShipment
    // Adds a new Shipment object to the ArrayList.
    //
    // CONCEPT: PARAMETER -- The method accepts a Shipment reference.
    //          Because of polymorphism, this could be any subclass.
    // CONCEPT: RETURN TYPE void -- This method performs an action but
    //          returns no value to the caller.
    // ============================================================
    public void addShipment(Shipment shipment) {
        shipments.add(shipment);
        System.out.println("\n  [OK] Shipment [" + shipment.getTrackingId() + "] added successfully!");
    }

    // ============================================================
    // METHOD: viewAllShipments
    // Iterates over all shipments and prints each one.
    //
    // CONCEPT: FOR-EACH LOOP (Enhanced for loop)
    // The 'for (Shipment s : shipments)' syntax is cleaner than a
    // traditional index-based for loop when you just need each element.
    // Under the hood, Java uses an Iterator to traverse the ArrayList.
    //
    // CONCEPT: POLYMORPHISM
    // Calling s.toString() triggers the OVERRIDDEN toString() of each
    // subclass (AirShipment or GroundShipment) at runtime automatically.
    // ============================================================
    public void viewAllShipments() {

        // CONCEPT: if-else -- Handle the empty case gracefully
        if (shipments.isEmpty()) {
            System.out.println("\n  [!] No shipments found. Add some first!");
            return; // Exit the method early
        }

        System.out.println("\n  ============================================");
        System.out.println("         ALL SHIPMENTS (" + shipments.size() + " total)");
        System.out.println("  ============================================");

        // CONCEPT: FOR-EACH LOOP over ArrayList
        for (Shipment s : shipments) {
            System.out.println(s); // Calls s.toString() implicitly
        }

        System.out.println("\n  Total Shipments Ever Created: " + Shipment.getTotalShipmentsCreated());
    }

    // ============================================================
    // METHOD: searchByTrackingId
    // Searches the ArrayList for a shipment whose tracking ID matches.
    //
    // CONCEPT: RETURN TYPE -- Returns a Shipment object (or null if not found)
    // CONCEPT: EXCEPTION HANDLING -- Throws InvalidTrackingIdException if
    //          the input ID format is blank or null
    // CONCEPT: for loop with index -- used here to demonstrate the
    //          traditional for loop alongside the for-each loop above
    // ============================================================
    public Shipment searchByTrackingId(String trackingId) throws InvalidTrackingIdException {

        // CONCEPT: Input Validation + Custom Exception
        if (trackingId == null || trackingId.trim().isEmpty()) {
            throw new InvalidTrackingIdException("Tracking ID cannot be empty or blank!");
        }

        // CONCEPT: TRADITIONAL for LOOP with index counter
        // i starts at 0 (first index), runs while i < size, increments by 1 each time
        for (int i = 0; i < shipments.size(); i++) {
            Shipment current = shipments.get(i); // .get(i) retrieves element at index i

            // CONCEPT: equals() -- Uses our overridden equals() method
            // to compare by tracking ID, not memory address
            if (current.getTrackingId().equalsIgnoreCase(trackingId.trim())) {
                return current; // Found it! Return immediately.
            }
        }

        // If the loop finishes without finding it, return null
        return null;
    }

    // ============================================================
    // METHOD: updateShipmentStatus
    // Finds a shipment by ID and updates its status.
    //
    // CONCEPT: RETURN TYPE boolean -- Returns true if update succeeded,
    //          false if the shipment was not found.
    // ============================================================
    public boolean updateShipmentStatus(String trackingId, String newStatus) {
        // CONCEPT: FOR-EACH LOOP — Iterate to find the matching shipment
        for (Shipment s : shipments) {
            if (s.getTrackingId().equalsIgnoreCase(trackingId.trim())) {
                s.setStatus(newStatus); // Use the setter -- respects encapsulation
                return true;
            }
        }
        return false; // Shipment not found
    }

    // ============================================================
    // METHOD: sortByWeight
    // Sorts the ArrayList by shipment weight (lightest first).
    //
    // CONCEPT: LAMBDA EXPRESSION
    // A Lambda is a short, anonymous function. Syntax: (params) -> body
    //
    // Instead of writing a full Comparator class:
    //   shipments.sort(new Comparator<Shipment>() {
    //       public int compare(Shipment a, Shipment b) {
    //           return Double.compare(a.getWeightKg(), b.getWeightKg());
    //       }
    //   });
    //
    // We write it in ONE line as a Lambda:
    //   shipments.sort((a, b) -> Double.compare(a.getWeightKg(), b.getWeightKg()))
    //
    // The (a, b) are the two elements being compared.
    // Double.compare returns: negative if a<b, 0 if equal, positive if a>b
    // ArrayList.sort() uses this to arrange all elements.
    // ============================================================
    public void sortByWeight() {
        // CONCEPT: LAMBDA EXPRESSION used with sort()
        shipments.sort((a, b) -> Double.compare(a.getWeightKg(), b.getWeightKg()));
        System.out.println("\n  [OK] Shipments sorted by weight (lightest first).");
    }

    // ============================================================
    // METHOD: generateSummaryReport
    // Builds and returns a full text report of all shipments.
    //
    // CONCEPT: StringBuilder -- Efficient string building in a loop.
    // Each .append() call adds to the buffer without creating new
    // String objects. The final .toString() converts it to a String.
    //
    // CONCEPT: RETURN TYPE String -- The caller receives the full report.
    // ============================================================
    public String generateSummaryReport() {
        StringBuilder report = new StringBuilder();

        // CONCEPT: String.format() for formatted output
        report.append("\n+================================================+\n");
        report.append("|        OmniTrack: Logistics Tracker            |\n");
        report.append("|            SUMMARY REPORT                      |\n");
        report.append("+================================================+\n");
        report.append(String.format("| Total Shipments Created : %-22d|\n", Shipment.getTotalShipmentsCreated()));
        report.append(String.format("| Active Records in DB    : %-22d|\n", shipments.size()));
        report.append("+------------------------------------------------+\n");

        // CONCEPT: WRAPPER CLASS -- Used to accumulate total revenue
        double totalRevenue = 0.0;

        // CONCEPT: for-each LOOP inside a method
        for (Shipment s : shipments) {
            // CONCEPT: getClass().getSimpleName() -- Reflection to get the class name
            report.append(String.format("| %-15s | %-12s | $%-10.2f|\n",
                s.getTrackingId(),
                s.getClass().getSimpleName(),
                s.calculateShippingCost()));

            totalRevenue += s.calculateShippingCost();
        }

        report.append("+------------------------------------------------+\n");
        report.append(String.format("| TOTAL PROJECTED REVENUE : $%-21.2f|\n", totalRevenue));
        report.append("+================================================+\n");

        return report.toString(); // .toString() converts StringBuilder to String
    }

    // ============================================================
    // METHOD: getShipmentCount
    // Simple utility to get how many shipments are currently stored.
    // ============================================================
    public int getShipmentCount() {
        return shipments.size();
    }

    // ============================================================
    // ========== FILE I/O -- OBJECT SERIALIZATION ==========
    // ============================================================

    // ============================================================
    // METHOD: saveToFile  (Object Serialization -- WRITING)
    //
    // CONCEPT: OBJECT SERIALIZATION (ObjectOutputStream)
    // Serialization converts a live Java object (our entire ArrayList)
    // into a sequence of bytes that can be written to a file.
    // This is how we achieve DATA PERSISTENCE -- the data survives
    // after the program closes and is reloaded next time it starts.
    //
    // STEPS:
    //  1. Open a FileOutputStream -- connects to the physical file
    //  2. Wrap it in ObjectOutputStream -- adds serialization ability
    //  3. Call .writeObject() -- converts ArrayList to bytes and writes
    //  4. Close the streams (done automatically with try-with-resources)
    //
    // CONCEPT: TRY-WITH-RESOURCES
    // 'try (ObjectOutputStream oos = ...)' automatically closes the
    // stream when the try block finishes -- even if an exception occurs.
    // This prevents resource leaks (unclosed file handles).
    //
    // CONCEPT: TRY-CATCH-FINALLY
    // catch(IOException e) -- handles file write errors
    // finally -- runs NO MATTER WHAT (success or failure)
    // ============================================================
    public void saveToFile() {
        System.out.println("\n  [System] Saving " + shipments.size() + " shipment(s) to disk...");

        // CONCEPT: TRY-WITH-RESOURCES — auto-closes streams
        try (ObjectOutputStream oos = new ObjectOutputStream(
                                          new FileOutputStream(DATA_FILE))) {

            // Write the ENTIRE ArrayList as a single serialized object
            oos.writeObject(shipments);
            System.out.println("  [System] Data saved successfully to '" + DATA_FILE + "'.");

        } catch (IOException e) {
            // CONCEPT: CATCH BLOCK -- Handle the exception gracefully
            // IOException covers: file not found, disk full, permission denied, etc.
            System.out.println("  [ERROR] Could not save data: " + e.getMessage());

        } finally {
            // CONCEPT: FINALLY BLOCK
            // This block ALWAYS runs, whether saving succeeded or failed.
            // It's used for cleanup actions or confirmation messages.
            System.out.println("  [System] Save operation complete.");
        }
    }

    // ============================================================
    // METHOD: loadFromFile  (Object Deserialization -- READING)
    //
    // CONCEPT: OBJECT DESERIALIZATION (ObjectInputStream)
    // Deserialization is the REVERSE of serialization -- it reads the
    // byte stream from the file and reconstructs the original Java
    // ArrayList<Shipment> object in memory, complete with all data.
    //
    // CONCEPT: UNCHECKED CAST WARNING
    // When we read with readObject(), Java returns an 'Object' type.
    // We must CAST it to ArrayList<Shipment>. The @SuppressWarnings
    // annotation tells the compiler we know about this and it's safe.
    //
    // CONCEPT: RETURN TYPE -- Returns an ArrayList<Shipment>
    // If the file doesn't exist yet (first run), returns an empty list.
    // ============================================================
    @SuppressWarnings("unchecked") // Safe cast: we know we saved ArrayList<Shipment>
    private ArrayList<Shipment> loadFromFile() {

        // CONCEPT: FILE EXISTENCE CHECK
        // Check if the data file actually exists before trying to read it.
        // On first launch, the file won't exist -- that's perfectly normal.
        File dataFile = new File(DATA_FILE);
        if (!dataFile.exists()) {
            System.out.println("  [System] No existing data file found. Starting fresh.");
            return new ArrayList<>(); // Return an empty list to start fresh
        }

        // CONCEPT: TRY-WITH-RESOURCES for reading
        try (ObjectInputStream ois = new ObjectInputStream(
                                         new FileInputStream(DATA_FILE))) {

            // CONCEPT: CASTING — readObject() returns Object, we cast to ArrayList<Shipment>
            ArrayList<Shipment> loaded = (ArrayList<Shipment>) ois.readObject();
            return loaded;

        } catch (FileNotFoundException e) {
            System.out.println("  [System] Data file not found. Starting fresh.");

        } catch (IOException e) {
            // Can happen if file is corrupted or from an incompatible class version
            System.out.println("  [ERROR] Could not read data file: " + e.getMessage());

        } catch (ClassNotFoundException e) {
            // Happens if the Shipment class changed and serialVersionUID doesn't match
            System.out.println("  [ERROR] Data file is incompatible with current code: " + e.getMessage());
        }

        // If any exception occurred, return an empty list so the program still runs
        return new ArrayList<>();
    }
}
