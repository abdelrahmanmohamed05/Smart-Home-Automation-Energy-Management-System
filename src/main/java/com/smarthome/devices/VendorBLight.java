package com.smarthome.devices;

/**
 * Concrete Product (Vendor B family): Smart Light.
 */
public class VendorBLight extends BaseSimulatedDevice implements Light {
    private int brightness = 80;

    public VendorBLight(String id, String name) {
        super(id, name, "Vendor B", "Light", "Brightness: 80%");
    }

    @Override
    public void turnOn() {
        state.setOn(true);
    }

    @Override
    public void turnOff() {
        state.setOn(false);
    }

    @Override
    public void setBrightness(int brightness) {
        this.brightness = Math.max(0, Math.min(100, brightness));
        state.setSettingSummary("Brightness: " + this.brightness + "%");
    }

    @Override
    public int getBrightness() {
        return brightness;
    }

    @Override
    public void applyCommand(String command, String value) {
        if (handleCommonCommand(command, value)) {
            return;
        }
        String cmd = command.trim().toUpperCase();
        if ("SET_BRIGHTNESS".equals(cmd) || "BRIGHTNESS".equals(cmd) || "SET".equals(cmd)) {
            setBrightness(parseIntOrDefault(value, brightness));
        }
    }
}
