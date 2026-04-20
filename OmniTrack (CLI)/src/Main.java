import models.AirShipment;
import models.GroundShipment;
import models.Shipment;
import services.LogisticsManager;
import exceptions.InvalidTrackingIdException;
import exceptions.InvalidWeightException;

import java.util.InputMismatchException;
import java.util.Scanner;

// ============================================================
// CONCEPT: MAIN CLASS -- Entry Point of a Java Application
// Every Java program starts execution from a class that contains
// the 'public static void main(String[] args)' method.
//
// This class acts as the USER INTERFACE LAYER. Its only job is:
//   1. Show menus to the user
//   2. Read user input via Scanner
//   3. Call the appropriate LogisticsManager methods
//   4. Display results back to the user
//
// All actual business logic is delegated to LogisticsManager.
// This separation makes the code clean and maintainable.
// ============================================================
public class Main {

    // ============================================================
    // CONCEPT: STATIC FIELD in Main class
    // Scanner is used throughout the program to read console input.
    // Making it 'static' means all static methods in this class
    // can access it without passing it as a parameter each time.
    // System.in is the standard input stream (the keyboard).
    // ============================================================
    private static final Scanner scanner = new Scanner(System.in);

    // Our service object -- handles all the shipment data operations
    private static LogisticsManager manager;

    // ============================================================
    // CONCEPT: main() METHOD -- The Program Entry Point
    // The JVM (Java Virtual Machine) calls this method automatically.
    // 'public'  -- accessible from anywhere
    // 'static'  -- belongs to the class, no object needed to call it
    // 'void'    -- returns nothing
    // 'String[] args' -- command-line arguments (unused here)
    // ============================================================
    public static void main(String[] args) {

        printBanner();

        // CONCEPT: OBJECT CREATION -- Create the service layer.
        // This triggers the LogisticsManager constructor, which
        // automatically loads any saved data from logistics.dat
        manager = new LogisticsManager();

        // CONCEPT: WHILE LOOP -- The Main Menu Loop
        // The program keeps running until the user selects Exit.
        boolean running = true;

        while (running) {
            printMainMenu();

            // CONCEPT: TRY-CATCH for InputMismatchException
            // If the user types "abc" when we expect a number,
            // nextInt() throws InputMismatchException. We catch it
            // gracefully instead of crashing the program.
            try {
                System.out.print("  Enter your choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume leftover newline after nextInt()

                // CONCEPT: SWITCH STATEMENT -- Multi-way decision.
                // Cleaner than many if-else/if chains when choosing from a fixed set.
                switch (choice) {
                    case 1:
                        handleAddShipment();
                        break;
                    case 2:
                        manager.viewAllShipments();
                        break;
                    case 3:
                        handleSearchShipment();
                        break;
                    case 4:
                        handleUpdateStatus();
                        break;
                    case 5:
                        // CONCEPT: LAMBDA EXPRESSION used inside sortByWeight()
                        manager.sortByWeight();
                        manager.viewAllShipments();
                        break;
                    case 6:
                        // CONCEPT: StringBuilder used inside generateSummaryReport()
                        System.out.println(manager.generateSummaryReport());
                        break;
                    case 0:
                        manager.saveToFile();
                        System.out.println("\n  Goodbye! Thank you for using OmniTrack. Stay on track!\n");
                        running = false; // Ends the while loop
                        break;
                    default:
                        // CONCEPT: default in switch -- handles any invalid menu number
                        System.out.println("\n  [!] Invalid option. Please choose a number from the menu.");
                }

            } catch (InputMismatchException e) {
                // CONCEPT: CATCH BLOCK -- handles non-integer input
                System.out.println("\n  [ERROR] Invalid input! Please enter a NUMBER, not text.");
                scanner.nextLine(); // Clear the bad input from the buffer
            }
        }

        scanner.close(); // Always close Scanner when done
    }

    // ============================================================
    // METHOD: handleAddShipment
    // Guides the user through adding a new Air or Ground shipment.
    //
    // CONCEPT: CUSTOM METHOD with no return value (void)
    // Breaking complex logic into methods keeps main() clean.
    //
    // CONCEPT: WRAPPER CLASSES
    // User input from Scanner is always a String.
    // Double.parseDouble(stringInput) converts it to a double.
    //
    // CONCEPT: TRY-CATCH-FINALLY around the whole add process.
    // ============================================================
    private static void handleAddShipment() {

        System.out.println("\n  ===================================");
        System.out.println("         ADD NEW SHIPMENT            ");
        System.out.println("  ===================================");

        try {
            // --- Common shipment fields ---
            System.out.print("  Sender Name         : ");
            String sender = scanner.nextLine().trim();

            System.out.print("  Receiver Name       : ");
            String receiver = scanner.nextLine().trim();

            System.out.print("  Destination City    : ");
            String destination = scanner.nextLine().trim();

            System.out.print("  Shipment Date (YYYY-MM-DD): ");
            String date = scanner.nextLine().trim();

            // CONCEPT: WRAPPER CLASS -- Double.parseDouble()
            // scanner.nextLine() returns the String "12.5".
            // Double.parseDouble() converts that String to a double primitive.
            // If the user types "twelve", this throws NumberFormatException.
            System.out.print("  Weight in kg        : ");
            double weight = Double.parseDouble(scanner.nextLine().trim()); // WRAPPER CLASS

            // --- Choose shipment type ---
            System.out.println("\n  Select Shipment Type:");
            System.out.println("  [1] Air Shipment");
            System.out.println("  [2] Ground Shipment");
            System.out.print("  Your choice: ");
            int typeChoice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            // CONCEPT: STATIC VARIABLE USE -- Generate a unique tracking ID number
            int nextNum = Shipment.getTotalShipmentsCreated() + 1;

            // CONCEPT: if-else -- branch based on user choice
            if (typeChoice == 1) {

                System.out.print("  Flight Number       : ");
                String flight = scanner.nextLine().trim();

                System.out.println("  Priority Level: [1] STANDARD  [2] EXPRESS");
                System.out.print("  Your choice: ");
                int priorityChoice = scanner.nextInt();
                scanner.nextLine();
                // Ternary operator: condition ? valueIfTrue : valueIfFalse
                String priority = (priorityChoice == 2) ? "EXPRESS" : "STANDARD";

                String trackingId = "AIR-" + String.format("%04d", nextNum);

                // CONCEPT: OBJECT CREATION of AirShipment subclass
                // CONCEPT: POLYMORPHISM -- stored as base type 'Shipment'
                Shipment newShipment = new AirShipment(
                    trackingId, sender, receiver, destination,
                    weight, date, flight, priority
                );
                manager.addShipment(newShipment);

            } else if (typeChoice == 2) {

                System.out.print("  Vehicle Plate       : ");
                String plate = scanner.nextLine().trim();

                // CONCEPT: WRAPPER CLASS -- Double.parseDouble() again
                System.out.print("  Distance in km      : ");
                double distance = Double.parseDouble(scanner.nextLine().trim());

                System.out.print("  Is it Fragile? (y/n): ");
                boolean fragile = scanner.nextLine().trim().equalsIgnoreCase("y");

                String trackingId = "GND-" + String.format("%04d", nextNum);

                // CONCEPT: OBJECT CREATION of GroundShipment subclass
                Shipment newShipment = new GroundShipment(
                    trackingId, sender, receiver, destination,
                    weight, date, plate, distance, fragile
                );
                manager.addShipment(newShipment);

            } else {
                System.out.println("\n  [!] Invalid type selection. Shipment NOT added.");
            }

        } catch (InvalidWeightException e) {
            // CONCEPT: CATCHING CUSTOM EXCEPTION
            // e.getMessage() returns the string passed to our custom exception
            System.out.println("\n  [ERROR] Validation Error: " + e.getMessage());

        } catch (NumberFormatException e) {
            // CONCEPT: NumberFormatException -- thrown by Double.parseDouble()
            // when the string is not a valid number (e.g., user typed "ten")
            System.out.println("\n  [ERROR] Invalid number. Please enter digits only (e.g., 12.5).");

        } catch (InputMismatchException e) {
            System.out.println("\n  [ERROR] Invalid input. Please answer with the correct type.");
            scanner.nextLine(); // Clear scanner buffer

        } finally {
            // CONCEPT: FINALLY BLOCK -- always runs, regardless of success/failure
            System.out.println("\n  ------------------------------------------");
        }
    }

    // ============================================================
    // METHOD: handleSearchShipment
    // Lets the user search for a shipment by Tracking ID.
    //
    // CONCEPT: TRY-CATCH for InvalidTrackingIdException (custom)
    // CONCEPT: null CHECK -- searchByTrackingId() returns null if not found
    // ============================================================
    private static void handleSearchShipment() {

        System.out.println("\n  ===================================");
        System.out.println("         SEARCH SHIPMENT             ");
        System.out.println("  ===================================");

        System.out.print("  Enter Tracking ID (e.g., AIR-0001): ");
        String id = scanner.nextLine().trim();

        try {
            Shipment found = manager.searchByTrackingId(id);

            // CONCEPT: null CHECK with if-else
            if (found != null) {
                System.out.println("\n  [OK] Shipment Found:");
                // CONCEPT: POLYMORPHISM -- toString() of the actual subclass is called
                System.out.println(found);
            } else {
                System.out.println("\n  [!] No shipment found with ID: '" + id + "'");
                System.out.println("      Tip: Check format (e.g., AIR-0001 or GND-0002)");
            }

        } catch (InvalidTrackingIdException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        }

        System.out.println("\n  ------------------------------------------");
    }

    // ============================================================
    // METHOD: handleUpdateStatus
    // Finds a shipment by ID and updates its delivery status.
    //
    // CONCEPT: RETURN TYPE boolean from updateShipmentStatus()
    // CONCEPT: switch for status mapping
    // ============================================================
    private static void handleUpdateStatus() {

        System.out.println("\n  ===================================");
        System.out.println("       UPDATE SHIPMENT STATUS        ");
        System.out.println("  ===================================");

        System.out.print("  Enter Tracking ID to update: ");
        String id = scanner.nextLine().trim();

        System.out.println("\n  Select New Status:");
        System.out.println("  [1] Pending");
        System.out.println("  [2] In Transit");
        System.out.println("  [3] Delivered");
        System.out.print("  Your choice: ");

        try {
            int statusChoice = scanner.nextInt();
            scanner.nextLine();

            // CONCEPT: SWITCH to map choice number to status string
            String newStatus;
            switch (statusChoice) {
                case 1:  newStatus = "Pending";    break;
                case 2:  newStatus = "In Transit"; break;
                case 3:  newStatus = "Delivered";  break;
                default:
                    System.out.println("  [!] Invalid choice.");
                    return;
            }

            // CONCEPT: RETURN TYPE boolean -- true if update succeeded
            boolean success = manager.updateShipmentStatus(id, newStatus);

            if (success) {
                System.out.println("  [OK] Status updated to '" + newStatus + "' for: " + id);
            } else {
                System.out.println("  [!] Shipment '" + id + "' not found. No changes made.");
            }

        } catch (InputMismatchException e) {
            System.out.println("  [ERROR] Please enter a valid menu number.");
            scanner.nextLine();
        }

        System.out.println("\n  ------------------------------------------");
    }

    // ============================================================
    // METHOD: printMainMenu
    // Prints the ASCII main menu to the console.
    // CONCEPT: CUSTOM METHOD (void, no parameters) for code clarity.
    // ============================================================
    private static void printMainMenu() {
        System.out.println("\n  +==========================================+");
        System.out.println("  |       OmniTrack: Logistics Tracker       |");
        System.out.println("  |                  v1.0                    |");
        System.out.println("  +==========================================+");
        System.out.println("  |  [1]  Add New Shipment                   |");
        System.out.println("  |  [2]  View All Shipments                 |");
        System.out.println("  |  [3]  Search by Tracking ID              |");
        System.out.println("  |  [4]  Update Shipment Status             |");
        System.out.println("  |  [5]  Sort by Weight & View              |");
        System.out.println("  |  [6]  Generate Summary Report            |");
        System.out.println("  |  [0]  Save & Exit                        |");
        System.out.println("  +==========================================+");
    }

    // ============================================================
    // METHOD: printBanner
    // Prints the ASCII art welcome banner on program startup.
    // ============================================================
    private static void printBanner() {
        System.out.println("\n");
        System.out.println("  **********************************************");
        System.out.println("  *                                            *");
        System.out.println("  *      OmniTrack: Logistics Tracker          *");
        System.out.println("  *              Version 1.0                   *");
        System.out.println("  *    Track Smarter. Ship Faster. Always.     *");
        System.out.println("  *                                            *");
        System.out.println("  **********************************************");
        System.out.println("  Initializing system and loading saved data...\n");
    }
}
