package labinventory;

/** Multimeters, calipers, etc. that need periodic calibration. */
public class MeasuringInstrument extends Equipment {
    private static final long serialVersionUID = 1L;
    private final String lastCalibration;

    public MeasuringInstrument(String id, String name, String category, int quantity,
                               String location, String lastCalibration) {
        super(id, name, category, quantity, location);
        this.lastCalibration = lastCalibration;
    }
    @Override public String getType() { return "Measuring"; }
    @Override public String getDetails() { return "Last calibration: " + lastCalibration; }
}
