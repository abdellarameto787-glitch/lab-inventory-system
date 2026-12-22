package labinventory;

/** Multimeters, calipers, etc. that need periodic calibration. */
public class MeasuringInstrument extends Equipment {
    private static final long serialVersionUID = 1L;
    private String lastCalibration;

    public MeasuringInstrument(String id, String name, String category, int quantity,
                               String location, String lastCalibration) {
        super(id, name, category, quantity, location);
        this.lastCalibration = lastCalibration == null ? "" : lastCalibration.trim();
    }
    @Override public String getType() { return "Measuring"; }
    @Override public String getDetails() { return "Last calibration: " + getDetailValue(); }
    @Override public String getDetailLabel() { return "Last calibration:"; }
    @Override public String getDetailValue() { return lastCalibration == null ? "" : lastCalibration; }
    @Override public void setDetailValue(String value) { this.lastCalibration = value == null ? "" : value.trim(); }
}
