package labinventory;

/** Computers, microcontroller boards, and related hardware. */
public class ComputerEquipment extends Equipment {
    private static final long serialVersionUID = 1L;
    private final String specs;

    public ComputerEquipment(String id, String name, String category, int quantity,
                             String location, String specs) {
        super(id, name, category, quantity, location);
        this.specs = specs;
    }
    @Override public String getType() { return "Computer"; }
    @Override public String getDetails() { return "Specs: " + specs; }
}
