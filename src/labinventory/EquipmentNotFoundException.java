package labinventory;

public class EquipmentNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;
    public EquipmentNotFoundException(String id) { super("No equipment found with ID: " + id); }
}
