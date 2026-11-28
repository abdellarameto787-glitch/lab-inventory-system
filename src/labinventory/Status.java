package labinventory;

/** Condition / availability states of a piece of equipment. */
public enum Status {
    AVAILABLE("Available"), IN_USE("In Use"), DAMAGED("Damaged"),
    UNDER_MAINTENANCE("Under Maintenance"), MISSING("Missing"), RETIRED("Retired");

    private final String label;
    Status(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
