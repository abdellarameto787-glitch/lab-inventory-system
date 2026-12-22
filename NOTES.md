# Testing Notes

Tested by: Yonas Fikadu Marga and Rameto Abdella Gemedo (on Rameto's computer, Yonas has no laptop)
Date: November 29, 2026
How: tested by hand in the running window (Windows, VS Code).

| # | Test | Expected | Result |
|---|------|----------|--------|
| 1 | Add two items with the same ID | Error "ID already exists" | PASS: error "Equipment ID already exists: 1234" |
| 2 | Add an item with an empty name | Error, nothing added | PASS: error "Name cannot be empty." |
| 3 | Add an item with quantity -3 or "abc" | Error, nothing added | PASS: errors for both, nothing added |
| 4 | Assign an item that is already In Use | Error, status unchanged | PASS: error "Cannot assign: item is currently In Use." |
| 5 | Return an item that is not assigned | Error | PASS: error "This item is not currently assigned." |
| 6 | Retire an item, then try to Assign it | Error | PASS: error "Cannot assign: item is currently Retired." |
| 7 | Add items, close the window, reopen | All items still there | PASS: items were still there |
| 8 | Search by a name, a location and a person | Only matching rows shown | PASS: only matching rows shown |
| 9 | Close the window twice in a row | inventory.dat.bak is created | PASS: inventory.dat.bak appeared |
| 10 | Add a Network item | Row shows Type = Network | PASS: Wifi row shows Type Network |
| 11 | Edit an item; try an empty name, -5 and abc | Row updates; errors for bad input | PASS: row updated, errors for bad input |
| 12 | Assign, Return, assign to someone else, click History | Both assignments listed | PASS: both assignments listed |
| 13 | Log Maintenance twice, click Maint. Records | Both entries listed | PASS: both entries listed |
| 14 | Export CSV, open the file | One row per item | PASS: one row per item |

## Bugs found

### Bug 1: "In Use" can be set without a person (FIXED - Dec 22, 2026)
- What I did: used Change Status to set item 1234 (Beaker) to In Use.
- What went wrong: the item shows In Use, but Assigned To is empty.
- Cause: Change Status calls setStatus(), which does not ask for a person. Only Assign does.
- Side effect: the item cannot be assigned again until it is returned or its status is changed.
- Fix: `InventoryManager.setStatus()` now rejects `Status.IN_USE` (and `null`) with an error pointing users to Assign, and `MainFrame.changeStatus()` omits `In Use` from the dropdown list.

### Bug 2: assignment history may stay "not yet returned" (FIXED - Dec 22, 2026)
- `retire()` and `setStatus()` clear the holder but never closed the assignment record, so History could show "not yet returned" for a Retired or Available item.
- Fix: added `InventoryManager.closeOpenAssignments(String id)` and called it from `returnEquipment()`, `retire()`, and `setStatus()`.

## Updates & Verification (December 22, 2026)
- Added polymorphic `getDetailLabel()`, `getDetailValue()`, and `setDetailValue()` to `Equipment` and all four subclasses (`ElectricalEquipment`, `MeasuringInstrument`, `ComputerEquipment`, `NetworkEquipment`), dropping `final` only on the detail field so `serialVersionUID = 1L` and existing `inventory.dat` files remain compatible.
- Updated `InventoryManager.editEquipment(...)` (added 6-arg overload; kept 5-arg overload preserving the existing detail value) and `MainFrame.edit()` to edit the type-specific field and reject retired items before opening the dialog.
- Updated `MainFrame.addDialog()` so the extra field label matches the selected equipment type (including `Model:` for Network).
- Added a `Details` column to the main table and CSV export (`ReportGenerator`), included type and details in `search()`, and laid out the 12 bottom action buttons in a 2×6 grid (`1100 x 520` window) so `Summary` and `Export CSV` are not clipped.
- Automated headless verification (`javac -Xlint:all` + temporary Java harness on OpenJDK 21.0.13): **33 passed, 0 failed** covering duplicate ID/input validation, Bug 1, Bug 2 (both `setStatus` and `retire`), type-specific editing (Electrical/Measuring/Network + 5-arg overload), search by type/detail, maintenance logging, summary counts, CSV quoting with `Details`, and `inventory.dat` + `.bak` save/reload.
- Manual GUI check recommended before final demo: open the window in Eclipse/VS Code and click through Add (check label changes), Edit (check type-specific field), Change Status (confirm `In Use` is absent), Retire/Change Status on an assigned item (check History shows returned), and confirm all 12 buttons fit cleanly.