# OmniTrack: Logistics Tracker — GUI Version

> *Track Smarter. Ship Faster. Always.*

A full Java Swing desktop GUI application — the graphical version of OmniTrack.
Built as an end-of-semester OOP project demonstrating all required Java concepts
inside a professional, dark-themed windowed interface.

---

## 📁 File Structure

```
OmniTrack (GUI)/
├── src/
│   ├── MainApp.java                  ← Entry point (Nimbus LAF + EDT launch)
│   │
│   ├── gui/
│   │   ├── AppTheme.java             ← All colors, fonts, and UI factory helpers
│   │   ├── MainWindow.java           ← Main JFrame: sidebar + CardLayout + status bar
│   │   ├── AddShipmentPanel.java     ← Form with Radio/GridBagLayout + Wrapper Classes
│   │   ├── ViewShipmentsPanel.java   ← JTable with custom color-coded renderer
│   │   ├── SearchPanel.java          ← Search by ID + exception handling + result display
│   │   ├── UpdateStatusPanel.java    ← JComboBox dropdown + boolean feedback
│   │   └── ReportPanel.java          ← StringBuilder report in dark JTextArea
│   │
│   ├── models/
│   │   ├── Shipment.java             ← Abstract class (same as CLI)
│   │   ├── AirShipment.java          ← Subclass: flight + priority
│   │   └── GroundShipment.java       ← Subclass: vehicle + distance + fragile
│   │
│   ├── services/
│   │   └── LogisticsManager.java     ← + getAllShipments() for JTable population
│   │
│   └── exceptions/
│       ├── InvalidWeightException.java
│       └── InvalidTrackingIdException.java
│
├── out/                              ← Compiled .class files (auto-created)
├── logistics.dat                     ← Auto-created binary save file
└── README.md
```

---

## ✅ GUI vs CLI — Concept Mapping

| Java Concept | CLI Location | GUI Location |
|---|---|---|
| Abstract Class / Inheritance | `Shipment.java` | Same (shared) |
| Polymorphism (`@Override`) | `calculateShippingCost()` | JTable renderer + report |
| Static Variable | `totalShipmentsCreated` | Tracking ID generation in AddPanel |
| ArrayList | `LogisticsManager` | Populated into `DefaultTableModel` |
| Lambda Expression | `sortByWeight()` | Sort button + ActionListeners |
| Object Serialization | `saveToFile()` | On window close + Save button |
| Custom Exceptions | `InvalidWeightException` | Caught in `AddShipmentPanel` |
| Wrapper Classes | `Double.parseDouble()` | Weight/Distance fields in form |
| StringBuilder | `generateSummaryReport()` | Displayed in `ReportPanel` JTextArea |
| **Event-Driven (GUI-new)** | — | ActionListeners, MouseAdapter, WindowAdapter |
| **CardLayout (GUI-new)** | — | `MainWindow` (panel switching) |
| **JTable + Renderer (GUI-new)** | — | `ViewShipmentsPanel` |

---

## 🚀 How to Compile & Run

> Open a terminal inside the **`OmniTrack (GUI)/`** folder.

### Compile
```bash
javac -d out src/MainApp.java src/gui/AppTheme.java src/gui/MainWindow.java src/gui/AddShipmentPanel.java src/gui/ViewShipmentsPanel.java src/gui/SearchPanel.java src/gui/UpdateStatusPanel.java src/gui/ReportPanel.java src/models/Shipment.java src/models/AirShipment.java src/models/GroundShipment.java src/services/LogisticsManager.java src/exceptions/InvalidWeightException.java src/exceptions/InvalidTrackingIdException.java
```

### Run
```bash
java -cp out MainApp
```

> **Data persistence:** `logistics.dat` is auto-created in `OmniTrack (GUI)/` when you
> click **Save Data Now** in the sidebar or answer **Yes** to the exit prompt.

---

## 🖥️ GUI Layout

```
+----------------------------------------------------------------------+
|  OmniTrack: Logistics Tracker  v1.0                   [_ ][ X]      |
+--------------------+--------------------------------------------------|
|  OmniTrack         |  [ Panel Header (dark blue bar) ]               |
|  Logistics Tracker |  ─────────────────────────────────────────────  |
|--------------------|                                                  |
|  = View All        |  Panel content:                                  |
|  + Add Shipment    |  • View All   → JTable with color-coded rows     |
|  ? Search by ID    |  • Add New    → Form with Air/Ground fields       |
|  ~ Update Status   |  • Search     → Text field + result card         |
|  % Summary Report  |  • Update     → JComboBox status chooser         |
|                    |  • Report     → Dark JTextArea with monospace     |
|  [S] Save Data     |                                                  |
+--------------------|--------------------------------------------------|
|  Status message...              Total Shipments: 3  |  v1.0          |
+----------------------------------------------------------------------+
```

---

## 🎨 Design Notes

- **Sidebar:** Dark navy `#12182A` with bright blue `#3A86FF` hover highlight
- **Status column:** Color-coded — 🟠 Pending · 🔵 In Transit · 🟢 Delivered
- **Report view:** Dark code-editor style background with light blue monospace text
- **Save on close:** Confirmation dialog asks to save before exiting

---

## 👨‍💻 Author

**OmniTrack: Logistics Tracker (GUI)** — BS Computer Science, OOP End-of-Semester Project
