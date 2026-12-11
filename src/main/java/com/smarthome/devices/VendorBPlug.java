package com.smarthome.devices;

/**
 * Concrete Product (Vendor B family): Smart Plug.
 */
public class VendorBPlug extends BaseSimulatedDevice implements Plug {
    private double powerWatts = 0.0;

    public VendorBPlug(String id, String name) {
        super(id, name, "Vendor B", "Plug", "Load: 0.0 W");
    }

    @Override
    public void turnOn() {
        state.setOn(true);
        if (powerWatts == 0.0) {
            setPowerWatts(45.0);
        }
    }

    @Override
    public void turnOff() {
        state.setOn(false);
        setPowerWatts(0.0);
    }

    @Override
    public double getPowerWatts() {
        return powerWatts;
    }

    @Override
    public void setPowerWatts(double watts) {
        this.powerWatts = Math.max(0.0, watts);
        state.setSettingSummary(String.format("Load: %.1f W", this.powerWatts));
    }

    @Override
    public void applyCommand(String command, String value) {
        if ("TURN_ON".equalsIgnoreCase(command) || "ON".equalsIgnoreCase(command)) {
            turnOn();
            return;
        }
        if ("TURN_OFF".equalsIgnoreCase(command) || "OFF".equalsIgnoreCase(command)) {
            turnOff();
            return;
        }
        if (handleCommonCommand(command, value)) {
            return;
        }
        String cmd = command.trim().toUpperCase();
        if ("SET_LOAD".equals(cmd) || "LOAD".equals(cmd) || "SET".equals(cmd)) {
            setPowerWatts(parseDoubleOrDefault(value, powerWatts));
        }
    }
}
