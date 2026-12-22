package labinventory;

/** Power supplies, oscilloscopes, signal generators, etc. */
public class ElectricalEquipment extends Equipment {
    private static final long serialVersionUID = 1L;
    private String voltageRating;

    public ElectricalEquipment(String id, String name, String category, int quantity,
                               String location, String voltageRating) {
        super(id, name, category, quantity, location);
        this.voltageRating = voltageRating == null ? "" : voltageRating.trim();
    }
    @Override public String getType() { return "Electrical"; }
    @Override public String getDetails() { return "Voltage rating: " + getDetailValue(); }
    @Override public String getDetailLabel() { return "Voltage rating:"; }
    @Override public String getDetailValue() { return voltageRating == null ? "" : voltageRating; }
    @Override public void setDetailValue(String value) { this.voltageRating = value == null ? "" : value.trim(); }
}
