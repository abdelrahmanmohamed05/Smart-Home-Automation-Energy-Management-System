package com.smarthome.devices;

/**
 * Concrete Product (Vendor A family): Thermostat.
 */
public class VendorAThermostat extends BaseSimulatedDevice implements Thermostat {
    private double targetTemperature = 22.0;
    private String mode = "AUTO";

    public VendorAThermostat(String id, String name) {
        super(id, name, "Vendor A", "Thermostat", "22.0 C (AUTO)");
        state.setOn(true);
    }

    @Override
    public void setTargetTemperature(double celsius) {
        this.targetTemperature = celsius;
        updateSettingSummary();
    }

    @Override
    public double getTargetTemperature() {
        return targetTemperature;
    }

    @Override
    public void setMode(String mode) {
        if (mode != null && !mode.isBlank()) {
            this.mode = mode.trim().toUpperCase();
            state.setOn(!"OFF".equals(this.mode));
            updateSettingSummary();
        }
    }

    @Override
    public String getMode() {
        return mode;
    }

    private void updateSettingSummary() {
        state.setSettingSummary(String.format("%.1f C (%s)", targetTemperature, mode));
    }

    @Override
    public void applyCommand(String command, String value) {
        if (handleCommonCommand(command, value)) {
            return;
        }
        String cmd = command.trim().toUpperCase();
        if ("SET_TEMP".equals(cmd) || "TEMP".equals(cmd) || "SET".equals(cmd)) {
            setTargetTemperature(parseDoubleOrDefault(value, targetTemperature));
        } else if ("SET_MODE".equals(cmd) || "MODE".equals(cmd)) {
            setMode(value);
        }
    }
}
