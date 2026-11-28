
package labinventory;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * One borrow event: who took the item, when, and when it came back.
 */
public class Assignment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String equipmentId;
    private final String person;
    private final LocalDate dateAssigned = LocalDate.now();
    private LocalDate dateReturned;

    public Assignment(String equipmentId, String person) {
        this.equipmentId = equipmentId;
        this.person = person;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public boolean isReturned() {
        return dateReturned != null;
    }

    public void markReturned() {
        dateReturned = LocalDate.now();
    }

    @Override
    public String toString() {
        return person + " | assigned " + dateAssigned + " | "
                + (isReturned() ? "returned " + dateReturned : "not yet returned");
    }
}

