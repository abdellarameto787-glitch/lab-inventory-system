
package labinventory;

import java.io.*;
import java.util.*;

/**
 * Core logic. HashMap gives O(1) lookup by ID and makes duplicate-ID checks cheap;
 * ArrayList keeps maintenance and assignment records in the order they were logged.
 */
public class InventoryManager {
    private HashMap<String, Equipment> items = new HashMap<>();
    private ArrayList<MaintenanceRecord> maintenanceLog = new ArrayList<>();
    private ArrayList<Assignment> assignmentLog = new ArrayList<>();

    public void addEquipment(Equipment e) throws DuplicateIdException {
        if (items.containsKey(e.getId())) {
            throw new DuplicateIdException(e.getId());
        }
        items.put(e.getId(), e);
    }

    public Equipment find(String id) throws EquipmentNotFoundException {
        Equipment e = items.get(id);
        if (e == null) {
            throw new EquipmentNotFoundException(id);
        }
        return e;
    }

    /** Equipment is never deleted; it is marked Retired so history is kept. */
    public void retire(String id) throws EquipmentNotFoundException {
        Equipment e = find(id);
        e.setAssignedTo(null);
        e.setStatus(Status.RETIRED);
        closeOpenAssignments(id);
    }

    public void assign(String id, String person) throws EquipmentNotFoundException {
        if (person == null || person.trim().isEmpty()) {
            throw new IllegalArgumentException("Responsible person's name is required.");
        }

        Equipment e = find(id);

        if (e.getStatus() != Status.AVAILABLE) {
            throw new IllegalStateException(
                    "Cannot assign: item is currently " + e.getStatus() + ".");
        }

        e.setAssignedTo(person.trim());
        e.setStatus(Status.IN_USE);

        // Record this assignment.
        assignmentLog.add(new Assignment(id, person.trim()));
    }

    public void returnEquipment(String id) throws EquipmentNotFoundException {
        Equipment e = find(id);

        if (e.getStatus() != Status.IN_USE) {
            throw new IllegalStateException("This item is not currently assigned.");
        }

        e.setAssignedTo(null);
        e.setStatus(Status.AVAILABLE);

        // Mark the current assignment as returned.
        closeOpenAssignments(id);
    }

    private void closeOpenAssignments(String id) {
        for (Assignment a : assignmentLog) {
            if (a.getEquipmentId().equals(id) && !a.isReturned()) {
                a.markReturned();
            }
        }
    }

    public void transfer(String id, String newLocation)
            throws EquipmentNotFoundException {
        if (newLocation == null || newLocation.trim().isEmpty()) {
            throw new IllegalArgumentException("New location is required.");
        }
        find(id).setLocation(newLocation.trim());
    }

    public void editEquipment(String id, String name, String category,
            int quantity, String location) throws EquipmentNotFoundException {
        editEquipment(id, name, category, quantity, location, find(id).getDetailValue());
    }

    public void editEquipment(String id, String name, String category,
            int quantity, String location, String detail) throws EquipmentNotFoundException {
        Equipment e = find(id);
        if (e.getStatus() == Status.RETIRED) {
            throw new IllegalStateException("Retired equipment cannot be edited.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        e.setName(name.trim());
        e.setCategory(category == null ? "" : category.trim());
        e.setQuantity(quantity);
        e.setLocation(location == null ? "" : location.trim());
        e.setDetailValue(detail);
    }
    




    public void setStatus(String id, Status s)
            throws EquipmentNotFoundException {
        if (s == null) {
            throw new IllegalArgumentException("Status is required.");
        }
        if (s == Status.IN_USE) {
            throw new IllegalStateException(
                    "Cannot set status to In Use here. Use Assign to specify who holds the item.");
        }
        Equipment e = find(id);
        e.setStatus(s);
        e.setAssignedTo(null);
        closeOpenAssignments(id);
    }

    public void logMaintenance(String id, String description)
            throws EquipmentNotFoundException {
        find(id);

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required.");
        }

        maintenanceLog.add(new MaintenanceRecord(id, description.trim()));
    }

    public List<MaintenanceRecord> getMaintenanceFor(String id) {
        List<MaintenanceRecord> out = new ArrayList<>();

        for (MaintenanceRecord r : maintenanceLog) {
            if (r.getEquipmentId().equals(id)) {
                out.add(r);
            }
        }

        return out;
    }

    /** Returns all assignment records for one equipment ID. */
    public List<Assignment> getAssignmentsFor(String id) {
        List<Assignment> out = new ArrayList<>();

        for (Assignment a : assignmentLog) {
            if (a.getEquipmentId().equals(id)) {
                out.add(a);
            }
        }

        return out;
    }

    /** All items sorted by ID. */
    public List<Equipment> getAll() {
        List<Equipment> list = new ArrayList<>(items.values());
        list.sort(Comparator.comparing(Equipment::getId));
        return list;
    }

    /** Case-insensitive match on ID, name, category, location, or assigned person. */
    public List<Equipment> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Equipment> out = new ArrayList<>();

        for (Equipment e : getAll()) {
            String hay = (e.getId() + " " + e.getName() + " " + e.getType()
                    + " " + e.getCategory() + " " + e.getLocation() + " "
                    + e.getDetails() + " "
                    + (e.getAssignedTo() == null ? "" : e.getAssignedTo()))
                    .toLowerCase();

            if (hay.contains(k)) {
                out.add(e);
            }
        }

        return out;
    }

    public Map<Status, Integer> summary() {
        Map<Status, Integer> counts = new EnumMap<>(Status.class);

        for (Status s : Status.values()) {
            counts.put(s, 0);
        }

        for (Equipment e : items.values()) {
            counts.merge(e.getStatus(), 1, Integer::sum);
        }

        return counts;
    }

    public int getMaintenanceCount() {
        return maintenanceLog.size();
    }

    // ---- persistence ----

   public void save(String path) throws IOException {
    File f = new File(path);
    if (f.exists()) {
        java.nio.file.Files.copy(f.toPath(), new File(path + ".bak").toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }
    try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path))) {
        out.writeObject(items);
        out.writeObject(maintenanceLog);
        out.writeObject(assignmentLog);
    
}
    }

    @SuppressWarnings("unchecked")
    public void load(String path) throws IOException, ClassNotFoundException {
        File f = new File(path);

        if (!f.exists()) {
            return; // First run: nothing to load.
        }

        try (ObjectInputStream in =
                new ObjectInputStream(new FileInputStream(f))) {
            items = (HashMap<String, Equipment>) in.readObject();
            maintenanceLog = (ArrayList<MaintenanceRecord>) in.readObject();

            // Allows older save files without assignment history to load.
            try {
                assignmentLog = (ArrayList<Assignment>) in.readObject();
            } catch (EOFException ex) {
                assignmentLog = new ArrayList<>();
            }
        }
    }
}
