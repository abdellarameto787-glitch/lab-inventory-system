package labinventory;

import java.io.Serializable;

/** Abstract base class for all laboratory equipment (Abstraction + Encapsulation). */
public abstract class Equipment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String category;
    private int quantity;
    private String location;
    private String assignedTo;   // null when nobody holds it
    private Status status = Status.AVAILABLE;

    protected Equipment(String id, String name, String category, int quantity, String location) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("ID cannot be empty.");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        this.id = id.trim();
        this.name = name.trim();
        this.category = category == null ? "" : category.trim();
        this.quantity = quantity;
        this.location = location == null ? "" : location.trim();
    }

    /** Each subclass names its own type (Polymorphism). */
    public abstract String getType();
    /** Each subclass describes its type-specific detail (Polymorphism). */
    public abstract String getDetails();
    /** Label shown in forms for the subclass-specific field (Polymorphism). */
    public abstract String getDetailLabel();
    /** Current value of the subclass-specific field (Polymorphism). */
    public abstract String getDetailValue();
    /** Updates the subclass-specific field (Polymorphism). */
    public abstract void setDetailValue(String value);

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public String getLocation() { return location; }
    public String getAssignedTo() { return assignedTo; }
    public Status getStatus() { return status; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        this.quantity = quantity;
    }
    public void setLocation(String location) { this.location = location; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public void setStatus(Status status) { this.status = status; }

    @Override public String toString() {
        return id + " | " + name + " (" + getType() + ") | " + location + " | " + status;
    }
}
