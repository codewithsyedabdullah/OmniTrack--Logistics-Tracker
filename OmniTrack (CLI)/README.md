# OmniTrack: Logistics Tracker

> *Track Smarter. Ship Faster. Always.*

A console-based Java application built as an end-of-semester OOP project.
Demonstrates all core Java concepts: Inheritance, Polymorphism, Serialization,
Lambdas, Custom Exceptions, ArrayList, StringBuilder, Wrapper Classes, and more.

---

## 📁 Project File Structure

```
OOPs-Project/
│
├── src/
│   ├── Main.java                           ← Entry point, console menu (Scanner)
│   │
│   ├── models/
│   │   ├── Shipment.java                   ← Abstract base class (Serializable)
│   │   ├── AirShipment.java                ← Subclass: flight number + priority level
│   │   └── GroundShipment.java             ← Subclass: vehicle + distance + fragile flag
│   │
│   ├── services/
│   │   └── LogisticsManager.java           ← ArrayList CRUD, File I/O, Lambda sort
│   │
│   └── exceptions/
│       ├── InvalidWeightException.java     ← Custom checked exception #1
│       └── InvalidTrackingIdException.java ← Custom checked exception #2
│
├── logistics.dat                           ← Auto-created binary save file (serialized)
└── README.md
```

---

## ✅ OOP Concepts Checklist

| Concept | Where Used |
|---|---|
| **Abstract Class** | `Shipment.java` — class declaration with `abstract` keyword |
| **Inheritance** (`extends`) | `AirShipment`, `GroundShipment` both extend `Shipment` |
| **Polymorphism** (`@Override`) | `calculateShippingCost()` overridden differently in each subclass |
| **Encapsulation** | All fields `private`, accessed only via getters/setters |
| **Static Variable** | `Shipment.totalShipmentsCreated` — shared counter across all objects |
| **toString() Override** | `Shipment.toString()` + extended in both subclasses |
| **equals() Override** | `Shipment.equals()` — compares two shipments by tracking ID |
| **ArrayList** | `ArrayList<Shipment>` in `LogisticsManager` — the in-memory database |
| **Custom Exceptions** | `InvalidWeightException`, `InvalidTrackingIdException` |
| **try-catch-finally** | `Main.java` (user input) and `LogisticsManager.java` (file I/O) |
| **Object Serialization** | `saveToFile()` / `loadFromFile()` in `LogisticsManager` |
| **Lambda Expression** | `shipments.sort((a, b) -> Double.compare(...))` in `sortByWeight()` |
| **Wrapper Classes** | `Double.parseDouble(input)` when reading weight and distance |
| **StringBuilder** | `generateSummaryReport()` and all `toString()` methods |
| **while loop** | Main menu loop in `Main.java` |
| **for / for-each loop** | Iterating ArrayList in search, display, and report methods |
| **switch statement** | Menu navigation and status update choices in `Main.java` |

---

## 🚀 How to Compile & Run

### Prerequisites
- Java JDK 8 or higher installed
- A terminal/command prompt opened in the **`OOPs-Project/`** root folder

### Step 1 — Compile all source files

```bash
javac -d out src/Main.java src/models/Shipment.java src/models/AirShipment.java src/models/GroundShipment.java src/services/LogisticsManager.java src/exceptions/InvalidWeightException.java src/exceptions/InvalidTrackingIdException.java
```

### Step 2 — Run the program

```bash
java -cp out Main
```

> **Note:** `logistics.dat` is created automatically in the folder where you run the program.
> All data is saved when you choose **[0] Save & Exit** and reloaded automatically on the next launch.

---

## 💡 Menu Options Guide

```
[1] Add New Shipment     → Choose Air or Ground, enter all details
[2] View All Shipments   → Lists every shipment stored in memory
[3] Search by Tracking ID → Enter a Tracking ID like AIR-0001 or GND-0002
[4] Update Shipment Status → Change: Pending → In Transit → Delivered
[5] Sort by Weight & View  → Lambda sorts list lightest-first, then displays
[6] Generate Summary Report → StringBuilder report with total projected revenue
[0] Save & Exit           → Serializes ArrayList to logistics.dat, then exits
```

---

## 📦 Tracking ID Format

| Shipment Type   | Example ID  | Cost Formula                              |
|----------------|-------------|-------------------------------------------|
| Air Shipment   | `AIR-0001`  | Weight × $8.50 (×1.75 if EXPRESS)        |
| Ground Shipment| `GND-0002`  | (Distance × $1.20) + (Weight × $0.50) + $15 if Fragile |

---

## 🔑 Key Design Decisions

- **Service Layer** (`LogisticsManager`) is completely separate from the **UI Layer** (`Main`). This is the *Separation of Concerns* principle.
- **Abstract class** `Shipment` enforces that every subclass *must* implement `calculateShippingCost()` — impossible to forget.
- **Serialization** uses the entire `ArrayList<Shipment>` as a single object, so one `writeObject()` call saves everything.
- **Lambda** replaces a verbose anonymous `Comparator` class with a single readable line.

---

## 👨‍💻 Author

**OmniTrack: Logistics Tracker** — BS Computer Science, End-of-Semester OOP Project