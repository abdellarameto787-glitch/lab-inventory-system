package labinventory;

/** Computers, microcontroller boards, and related hardware. */
public class ComputerEquipment extends Equipment {
    private static final long serialVersionUID = 1L;
    private String specs;

    public ComputerEquipment(String id, String name, String category, int quantity,
                             String location, String specs) {
        super(id, name, category, quantity, location);
        this.specs = specs == null ? "" : specs.trim();
    }
    @Override public String getType() { return "Computer"; }
    @Override public String getDetails() { return "Specs: " + getDetailValue(); }
    @Override public String getDetailLabel() { return "Specs:"; }
    @Override public String getDetailValue() { return specs == null ? "" : specs; }
    @Override public void setDetailValue(String value) { this.specs = value == null ? "" : value.trim(); }
}
