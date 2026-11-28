package labinventory;

/** Routers, switches, and other networking hardware. */
public class NetworkEquipment extends Equipment {
    private static final long serialVersionUID = 1L;
    private final String model;

    public NetworkEquipment(String id, String name, String category, int quantity,
                            String location, String model) {
        super(id, name, category, quantity, location);
        this.model = model;
    }
    @Override public String getType() { return "Network"; }
    @Override public String getDetails() { return "Model: " + model; }
}