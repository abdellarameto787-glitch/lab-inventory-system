# Laboratory Equipment Inventory Management System

CS 2010 (Object-Oriented Programming) final project — **Group 1** (Shaggar Institute of Technology, Department of Electrical Engineering).

- Rameto Abdella Gemedo (Team Leader)
- Ibsa Alemayehu Asefa
- Ayub Hussein Sheka
- Amrella Mohammed Chamiso
- Burka Asfaw Yadasa
- Yonas Fikadu Marga

## Features

- **Manage 4 equipment types:** Electrical (`Voltage rating`), Measuring (`Last calibration`), Computer (`Specs`), and Network (`Model`) with polymorphic type/detail handling.
- **Validation & custom exceptions:** Rejects duplicate IDs (`DuplicateIdException`), missing items (`EquipmentNotFoundException`), empty names, negative quantities, and invalid state changes.
- **Edit items:** Update name, category, quantity, location, and the type-specific field (retired items cannot be edited).
- **Search & view:** Case-insensitive search across ID, name, type, category, location, assigned person, and details. All 9 columns including `Details` are shown in the table.
- **Assign, return, move, status & retire:** Tracks six statuses (`Available`, `In Use`, `Damaged`, `Under Maintenance`, `Missing`, `Retired`). `In Use` can only be set through **Assign** (which requires a responsible person and records history). Retiring or changing an item's status automatically closes any open assignment record.
- **History & maintenance logs:** View per-item assignment history and timestamped maintenance/fault records.
- **Summary & CSV export:** View counts per status plus total maintenance records, or export the sorted inventory (including `Details`) to an Excel-compatible CSV file.
- **Persistence with backup:** Saves equipment, maintenance logs, and assignment history to `inventory.dat` on exit and copies the previous save to `inventory.dat.bak` first.

## Run in Eclipse

1. **File > New > Java Project**, name it `LabInventory`.
2. Copy the `src/labinventory` folder into the project's `src` folder.
3. Right-click `Main.java` > **Run As > Java Application**.

## Run from the command line

```bash
mkdir -p bin
javac -d bin src/labinventory/*.java
java -cp bin labinventory.Main
```

On Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
javac -d bin src/labinventory/*.java
java -cp bin labinventory.Main
```

Data is saved automatically to `inventory.dat` (with backup `inventory.dat.bak`) when you close the window. Both files are ignored by Git.
