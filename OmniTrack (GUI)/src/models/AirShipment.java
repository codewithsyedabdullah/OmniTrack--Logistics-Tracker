package models;

import exceptions.InvalidWeightException;

// ============================================================
// CONCEPT: INHERITANCE
// AirShipment EXTENDS Shipment. This means AirShipment inherits
// ALL the fields (trackingId, weight, etc.) and methods (getters,
// setters, toString, equals) from the parent class Shipment.
//
// The 'extends' keyword creates an "IS-A" relationship:
//   → An AirShipment IS-A Shipment. (Always true)
//   → A Shipment IS-A AirShipment. (NOT necessarily true)
//
// AirShipment adds its own unique data: 'flightNumber' and
// 'priorityLevel'. These don't exist in the base Shipment class.
// ============================================================
public class AirShipment extends Shipment {

    private static final long serialVersionUID = 101L;

    // ============================================================
    // CONCEPT: SUBCLASS-SPECIFIC FIELDS
    // These fields are UNIQUE to air shipments only.
    // The base class Shipment knows nothing about these.
    // ============================================================
    private String flightNumber;    // e.g., "PK-302" — the flight carrying the cargo
    private String priorityLevel;   // "STANDARD" or "EXPRESS" — affects cost multiplier

    // ============================================================
    // CONCEPT: CONSTRUCTOR + super() CALL
    // When a subclass constructor runs, it MUST first call the
    // parent class constructor using super(). This ensures all the
    // common Shipment fields (trackingId, weight, etc.) get initialized.
    //
    // If you forget super(), Java automatically tries to call a
    // no-argument super() — but our Shipment has no such constructor,
    // so it would cause a compile error. Always call super() explicitly.
    //
    // CONCEPT: EXCEPTION PROPAGATION
    // We declare 'throws InvalidWeightException' because our parent's
    // constructor (Shipment) throws it, and we must either handle it
    // or declare that we also throw it upward to our caller.
    // ============================================================
    public AirShipment(String trackingId, String senderName, String receiverName,
                       String destination, double weightKg, String shipmentDate,
                       String flightNumber, String priorityLevel)
                       throws InvalidWeightException {

        // CONCEPT: super() — Calls the parent Shipment constructor first.
        // This initializes all the common fields and validates the weight.
        super(trackingId, senderName, receiverName, destination, weightKg, shipmentDate);

        // After super() completes, initialize AirShipment-specific fields.
        this.flightNumber = flightNumber;
        this.priorityLevel = priorityLevel.toUpperCase(); // Normalize to uppercase
    }

    // ============================================================
    // CONCEPT: POLYMORPHISM — OVERRIDING AN ABSTRACT METHOD
    // The parent class declared: public abstract double calculateShippingCost();
    // We are NOW providing the actual implementation for AirShipment.
    //
    // The @Override annotation tells the compiler: "I intend to override
    // a method from the parent class." If you mistype the method name,
    // the compiler will catch it and warn you — without @Override,
    // a typo would just create a NEW method silently.
    //
    // AIR COST FORMULA:
    //   Base rate: $8.50 per kg
    //   EXPRESS multiplier: 1.75x the cost (75% more expensive)
    //   STANDARD multiplier: 1.0x (no extra cost)
    // ============================================================
    @Override
    public double calculateShippingCost() {
        // CONCEPT: final variable — 'baseCostPerKg' won't change after assignment
        final double baseCostPerKg = 8.50;

        // CONCEPT: CONDITIONAL (if-else) for business logic
        // Ternary operator: condition ? valueIfTrue : valueIfFalse
        double multiplier = priorityLevel.equals("EXPRESS") ? 1.75 : 1.0;

        return getWeightKg() * baseCostPerKg * multiplier;
    }

    // ============================================================
    // CONCEPT: GETTERS for subclass-specific fields
    // ============================================================
    public String getFlightNumber()  { return flightNumber; }
    public String getPriorityLevel() { return priorityLevel; }

    // ============================================================
    // CONCEPT: METHOD OVERRIDING — toString() extension
    // We call super.toString() to get the base class display first,
    // then add the air-specific details on top of it.
    // This avoids code duplication.
    // ============================================================
    @Override
    public String toString() {
        // Start with the parent's toString output, then add our extras
        StringBuilder sb = new StringBuilder(super.toString());
        // We insert the extra lines before the closing box character
        // For simplicity, we append them at the end
        String extra = "\n  | Flight Number  : " + flightNumber +
                       "\n  | Priority       : " + priorityLevel;
        // Insert before the last closing line of the box
        int lastLine = sb.lastIndexOf("  +");
        sb.insert(lastLine, extra + "\n");
        return sb.toString();
    }
}
