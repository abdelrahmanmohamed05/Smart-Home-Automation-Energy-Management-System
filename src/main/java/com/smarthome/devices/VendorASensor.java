package com.smarthome.devices;

/**
 * Concrete Product (Vendor A family): Environmental Sensor.
 */
public class VendorASensor extends BaseSimulatedDevice implements Sensor {
    private final String sensorKind;
    private double reading = 23.5;

    public VendorASensor(String id, String name) {
        super(id, name, "Vendor A", "Sensor", "Temperature: 23.5");
        this.sensorKind = "Temperature";
        state.setOn(true);
    }

    @Override
    public String getSensorKind() {
        return sensorKind;
    }

    @Override
    public double readValue() {
        return reading;
    }

    @Override
    public void setSimulatedValue(double value) {
        this.reading = value;
        state.setSettingSummary(sensorKind + ": " + String.format("%.1f", reading));
    }

    @Override
    public void applyCommand(String command, String value) {
        if (handleCommonCommand(command, value)) {
            return;
        }
        String cmd = command.trim().toUpperCase();
        if ("SET_VALUE".equals(cmd) || "VALUE".equals(cmd) || "SET".equals(cmd)) {
            setSimulatedValue(parseDoubleOrDefault(value, reading));
        }
    }
}
