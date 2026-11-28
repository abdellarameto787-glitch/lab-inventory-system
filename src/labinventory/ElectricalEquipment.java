package labinventory;

/** Power supplies, oscilloscopes, signal generators, etc. */
public class ElectricalEquipment extends Equipment {
    private static final long serialVersionUID = 1L;
    private final String voltageRating;

    public ElectricalEquipment(String id, String name, String category, int quantity,
                               String location, String voltageRating) {
        super(id, name, category, quantity, location);
        this.voltageRating = voltageRating;
    }
    @Override public String getType() { return "Electrical"; }
    @Override public String getDetails() { return "Voltage rating: " + voltageRating; }
}
