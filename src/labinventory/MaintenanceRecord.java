package labinventory;

import java.io.Serializable;
import java.time.LocalDate;

/** One fault / repair entry for a piece of equipment. */
public class MaintenanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String equipmentId;
    private final String description;
    private final LocalDate date = LocalDate.now();

    public MaintenanceRecord(String equipmentId, String description) {
        this.equipmentId = equipmentId;
        this.description = description;
    }
    public String getEquipmentId() { return equipmentId; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }
    @Override public String toString() { return date + " [" + equipmentId + "] " + description; }
}
