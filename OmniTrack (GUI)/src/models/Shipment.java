package models;

import java.io.Serializable;
import exceptions.InvalidWeightException;

// ============================================================
// CONCEPT: ABSTRACT CLASS
// An abstract class is a class that CANNOT be instantiated directly.
// You can never write: new Shipment() — that would cause a compile error.
//
// WHY USE IT? A "Shipment" in real life is a concept. What actually
// exists is an AirShipment or GroundShipment. The abstract class defines
// the shared blueprint (common fields & methods), while forcing
// each subclass to implement its own version of abstract methods.
//
// CONCEPT: SERIALIZABLE INTERFACE
// By implementing Serializable, we tell Java that objects of this class
// (and its subclasses) CAN be converted into a byte stream and saved
// to a file. This is the foundation of our file persistence feature.
// The 'implements' keyword is used to apply an interface.
// ============================================================
public abstract class Shipment implements Serializable {

    // CONCEPT: SERIALVERSIONUID — Required for Serializable classes.
    // If you ever change this class, increment this number so Java
    // knows the old saved file is incompatible with the new class version.
    private static final long serialVersionUID = 100L;

    // ============================================================
    // CONCEPT: STATIC VARIABLE (Class-Level Variable)
    // A 'static' variable belongs to the CLASS itself, not to any
    // single object. All Shipment objects share THE SAME counter.
    //
    // Every time a new Shipment is created (in any subclass constructor),
    // this number goes up by 1. It acts like a global shipment counter.
    //
    // To access it: Shipment.totalShipmentsCreated (using class name)
    // ============================================================
    private static int totalShipmentsCreated = 0;

    // ============================================================
    // CONCEPT: ENCAPSULATION (private fields + public getters/setters)
    // All fields are 'private' — they can ONLY be accessed through
    // getter and setter methods. This protects the data from being
    // set to invalid values directly (e.g., negative weight).
    //
    // This is one of the four pillars of Object-Oriented Programming (OOP).
    // ============================================================
    private String trackingId;        // Unique ID for this shipment (e.g., "AIR-001")
    private String senderName;        // Name of the person sending the package
    private String receiverName;      // Name of the person receiving the package
    private String destination;       // City/Country the package is going to
    private double weightKg;          // Weight of the package in kilograms
    private String status;            // Current status: "Pending", "In Transit", "Delivered"
    private String shipmentDate;      // Date the shipment was created (as a String, e.g., "2024-01-15")

    // ============================================================
    // CONCEPT: CONSTRUCTOR
    // A constructor is a special method that runs automatically when
    // you create a new object with the 'new' keyword.
    // It initializes all the fields of the object with the provided values.
    //
    // Notice we use 'this.fieldName = parameter' to distinguish between
    // the field (this.weightKg) and the parameter (weightKg).
    //
    // CONCEPT: EXCEPTION HANDLING in Constructor
    // We validate the weight right at creation time. If the weight is
    // invalid, we throw our custom exception BEFORE the object is created.
    // ============================================================
    public Shipment(String trackingId, String senderName, String receiverName,
                    String destination, double weightKg, String shipmentDate)
                    throws InvalidWeightException {

        // CONCEPT: INPUT VALIDATION with if-else
        // Before accepting the weight, we check if it makes logical sense.
        // A package cannot weigh 0 or less (negative weight is physically impossible).
        if (weightKg <= 0) {
            // CONCEPT: THROWING AN EXCEPTION
            // 'throw' creates and launches an exception object.
            // 'new InvalidWeightException(...)' creates our custom exception.
            // This STOPS the constructor from finishing — the object is NOT created.
            throw new InvalidWeightException(
                "Weight must be positive. You entered: " + weightKg + " kg"
            );
        }

        // If we reach here, validation passed. Now assign the values.
        this.trackingId = trackingId;
        this.senderName = senderName;
        this.receiverName = receiverName;
        this.destination = destination;
        this.weightKg = weightKg;
        this.shipmentDate = shipmentDate;
        this.status = "Pending"; // Default status for every new shipment

        // CONCEPT: STATIC VARIABLE INCREMENT
        // Every time ANY shipment object is created (Air or Ground),
        // this static counter increments. The ++ operator adds 1.
        totalShipmentsCreated++;
    }

    // ============================================================
    // CONCEPT: ABSTRACT METHOD
    // An abstract method has NO body — no curly braces, no code.
    // It ends with a semicolon. It's a PROMISE: "Every subclass MUST
    // implement this method, or it will fail to compile."
    //
    // This forces AirShipment and GroundShipment to each define their
    // own cost calculation logic. This is POLYMORPHISM at work.
    // ============================================================
    public abstract double calculateShippingCost();

    // ============================================================
    // CONCEPT: GETTERS (Accessor Methods)
    // These public methods allow CONTROLLED access to private fields.
    // They return the value of the field without letting anyone change it.
    // ============================================================
    public String getTrackingId()   { return trackingId; }
    public String getSenderName()   { return senderName; }
    public String getReceiverName() { return receiverName; }
    public String getDestination()  { return destination; }
    public double getWeightKg()     { return weightKg; }
    public String getStatus()       { return status; }
    public String getShipmentDate() { return shipmentDate; }

    // CONCEPT: STATIC GETTER — accesses the static field via a static method
    // Call it as: Shipment.getTotalShipmentsCreated()
    public static int getTotalShipmentsCreated() { return totalShipmentsCreated; }

    // Used when loading from file — we need to restore the counter
    public static void setTotalShipmentsCreated(int count) { totalShipmentsCreated = count; }

    // ============================================================
    // CONCEPT: SETTER (Mutator Methods)
    // Setters allow CONTROLLED modification of private fields.
    // This is the only place where we allow 'status' to be changed.
    // ============================================================
    public void setStatus(String status) {
        // CONCEPT: if-else for input validation inside a setter
        // We only allow specific valid status values to be set.
        if (status.equals("Pending") || status.equals("In Transit") || status.equals("Delivered")) {
            this.status = status;
        } else {
            System.out.println("  [WARNING] Invalid status. Keeping current status: " + this.status);
        }
    }

    // ============================================================
    // CONCEPT: METHOD OVERRIDING - toString()
    // toString() is a method inherited from Java's root class 'Object'.
    // Every class in Java automatically has it. By default it prints
    // something useless like "models.Shipment@1a2b3c".
    //
    // We OVERRIDE it with @Override annotation to print useful info.
    // This method is called automatically whenever you do: System.out.println(shipment)
    //
    // CONCEPT: StringBuilder for Efficient String Concatenation
    // Instead of using += to build strings (which creates many temporary
    // String objects in memory), StringBuilder is more efficient.
    // It works like a mutable string buffer that we append to.
    // ============================================================
    @Override
    public String toString() {

        // CONCEPT: StringBuilder
        // We initialize it with an empty buffer, then chain .append() calls.
        StringBuilder sb = new StringBuilder();
        sb.append("\n  +------------------------------------------+\n");
        sb.append("  | Tracking ID    : ").append(trackingId).append("\n");
        sb.append("  | Type           : ").append(this.getClass().getSimpleName()).append("\n");
        sb.append("  | Sender         : ").append(senderName).append("\n");
        sb.append("  | Receiver       : ").append(receiverName).append("\n");
        sb.append("  | Destination    : ").append(destination).append("\n");
        sb.append("  | Weight         : ").append(weightKg).append(" kg\n");
        sb.append("  | Status         : ").append(status).append("\n");
        sb.append("  | Date           : ").append(shipmentDate).append("\n");
        // CONCEPT: POLYMORPHISM -- calling calculateShippingCost() on the base class
        // reference triggers the OVERRIDDEN version in the actual subclass (Air or Ground).
        // Java decides at RUNTIME which version to call. This is "Dynamic Dispatch."
        sb.append("  | Shipping Cost  : $").append(String.format("%.2f", calculateShippingCost())).append("\n");
        sb.append("  +------------------------------------------+");

        // .toString() converts the StringBuilder back to a regular String
        return sb.toString();
    }

    // ============================================================
    // CONCEPT: METHOD OVERRIDING - equals()
    // equals() is also inherited from 'Object'. By default it checks
    // if two variables point to the EXACT same object in memory.
    //
    // We override it so that two Shipment objects are considered "equal"
    // if they have the SAME trackingId — which is our unique identifier.
    // This is needed for searching and comparison logic.
    // ============================================================
    @Override
    public boolean equals(Object obj) {
        // CONCEPT: instanceof — checks if 'obj' is a Shipment (or any subclass)
        // If obj is null or not a Shipment, we return false immediately.
        if (this == obj) return true; // Same memory reference = definitely equal
        if (obj == null || !(obj instanceof Shipment)) return false;

        // CONCEPT: CASTING — We cast 'Object' down to 'Shipment' so we can
        // access the getTrackingId() method. This is called "Downcasting."
        Shipment other = (Shipment) obj;

        // Two shipments are equal if their tracking IDs match
        return this.trackingId.equalsIgnoreCase(other.trackingId);
    }
}
