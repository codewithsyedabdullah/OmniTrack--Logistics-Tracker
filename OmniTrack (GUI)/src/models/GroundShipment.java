package models;

import exceptions.InvalidWeightException;

// ============================================================
// CONCEPT: INHERITANCE (Second Subclass)
// GroundShipment also extends Shipment. This demonstrates that
// ONE parent class can have MULTIPLE child classes — each with
// its own unique properties and cost formula.
//
// This is the power of inheritance:
//   - Common data lives in ONE place (Shipment base class)
//   - Unique data lives in each subclass
//   - No code is duplicated
//
// CONCEPT: POLYMORPHISM
// Because both AirShipment and GroundShipment are "Shipment" objects,
// you can store them in the SAME ArrayList<Shipment>.
// When you call shipment.calculateShippingCost(), Java automatically
// calls the right version at runtime. This is called Late Binding
// or Dynamic Method Dispatch.
// ============================================================
public class GroundShipment extends Shipment {

    private static final long serialVersionUID = 102L;

    // ============================================================
    // CONCEPT: SUBCLASS-SPECIFIC FIELDS
    // Ground shipments have different characteristics than air.
    // ============================================================
    private String vehiclePlate;     // License plate of the delivery truck (e.g., "LEA-4521")
    private double distanceKm;       // Distance to destination in kilometers (affects cost)
    private boolean isFragile;       // Whether the package needs special fragile handling

    // ============================================================
    // CONCEPT: CONSTRUCTOR with super() and multiple parameter types
    // Notice we have a 'boolean' parameter (isFragile). This shows
    // how constructors can accept various primitive data types.
    // ============================================================
    public GroundShipment(String trackingId, String senderName, String receiverName,
                          String destination, double weightKg, String shipmentDate,
                          String vehiclePlate, double distanceKm, boolean isFragile)
                          throws InvalidWeightException {

        // CONCEPT: super() — Parent constructor runs first, validates weight
        super(trackingId, senderName, receiverName, destination, weightKg, shipmentDate);

        // CONCEPT: INPUT VALIDATION in subclass constructor
        if (distanceKm <= 0) {
            // We re-use our InvalidWeightException here for demonstration,
            // but ideally you'd create an InvalidDistanceException too.
            throw new InvalidWeightException("Distance must be positive. Got: " + distanceKm);
        }

        this.vehiclePlate = vehiclePlate;
        this.distanceKm   = distanceKm;
        this.isFragile    = isFragile;
    }

    // ============================================================
    // CONCEPT: POLYMORPHISM — Overriding calculateShippingCost()
    // Ground shipping uses a completely different formula than Air.
    // The calling code doesn't need to know which formula is used —
    // it just calls calculateShippingCost() and gets the right answer.
    //
    // GROUND COST FORMULA:
    //   Base rate: $1.20 per km
    //   Weight surcharge: $0.50 per kg (heavier = more fuel)
    //   Fragile surcharge: flat $15.00 extra if isFragile == true
    // ============================================================
    @Override
    public double calculateShippingCost() {
        final double ratePerKm  = 1.20;
        final double ratePerKg  = 0.50;
        final double fragileFee = 15.00;

        double cost = (distanceKm * ratePerKm) + (getWeightKg() * ratePerKg);

        // CONCEPT: if statement with boolean — add fragile surcharge if needed
        if (isFragile) {
            cost += fragileFee;
        }

        return cost;
    }

    // ============================================================
    // CONCEPT: GETTERS for subclass-specific fields
    // ============================================================
    public String  getVehiclePlate() { return vehiclePlate; }
    public double  getDistanceKm()   { return distanceKm; }
    public boolean isFragile()       { return isFragile; }

    // ============================================================
    // CONCEPT: toString() OVERRIDE in subclass
    // Extend the parent's formatted string with ground-specific info.
    // ============================================================
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        String extra = "\n  | Vehicle Plate  : " + vehiclePlate +
                       "\n  | Distance       : " + distanceKm + " km" +
                       "\n  | Fragile        : " + (isFragile ? "YES" : "No");
        int lastLine = sb.lastIndexOf("  +");
        sb.insert(lastLine, extra + "\n");
        return sb.toString();
    }
}
