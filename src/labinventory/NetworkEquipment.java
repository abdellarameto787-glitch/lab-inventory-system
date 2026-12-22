package labinventory;

/** Routers, switches, and other networking hardware. */
public class NetworkEquipment extends Equipment {
    private static final long serialVersionUID = 1L;
    private String model;

    public NetworkEquipment(String id, String name, String category, int quantity,
                            String location, String model) {
        super(id, name, category, quantity, location);
        this.model = model == null ? "" : model.trim();
    }
    @Override public String getType() { return "Network"; }
    @Override public String getDetails() { return "Model: " + getDetailValue(); }
    @Override public String getDetailLabel() { return "Model:"; }
    @Override public String getDetailValue() { return model == null ? "" : model; }
    @Override public void setDetailValue(String value) { this.model = value == null ? "" : value.trim(); }
}