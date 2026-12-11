package com.smarthome.devices;

import com.smarthome.core.DeviceState;
import com.smarthome.devices.vendor_apis.VendorALightAPI;

/**
 * Adapter (Structural Pattern):
 * Translates VendorALightAPI (powerBit 1/0, lumens 0..1000)
 * into our application's Light / Device interface.
 */
public class VendorALightAdapter implements Light {
    private final VendorALightAPI api;

    public VendorALightAdapter(VendorALightAPI api) {
        this.api = api;
    }

    @Override
    public String getId() {
        return api.getSerialId();
    }

    @Override
    public String getName() {
        return api.getLabel();
    }

    @Override
    public String getType() {
        return "Light";
    }

    @Override
    public void turnOn() {
        api.switchPower(1);
    }

    @Override
    public void turnOff() {
        api.switchPower(0);
    }

    @Override
    public void setBrightness(int brightness) {
        int clamped = Math.max(0, Math.min(100, brightness));
        int lumens = clamped * 10; // Convert 0..100% into 0..1000 lumens
        api.setLumens(lumens);
    }

    @Override
    public int getBrightness() {
        return api.getLumens() / 10;
    }

    @Override
    public DeviceState getState() {
        boolean isOn = api.getPowerBit() == 1;
        String connection = api.isLinkAlive() ? "ONLINE" : "OFFLINE";
        String fault = "NONE".equalsIgnoreCase(api.getErrorCode()) ? "None" : api.getErrorCode();
        return new DeviceState(isOn, connection, fault, "Brightness: " + getBrightness() + "%");
    }

    @Override
    public String getStatus() {
        return "[Vendor A] " + getName() + " (Light) | " + getState();
    }

    @Override
    public void applyCommand(String command, String value) {
        if (command == null) {
            return;
        }
        switch (command.trim().toUpperCase()) {
            case "TURN_ON":
            case "ON":
                turnOn();
                break;
            case "TURN_OFF":
            case "OFF":
                turnOff();
                break;
            case "SET_BRIGHTNESS":
            case "BRIGHTNESS":
            case "SET":
                setBrightness(parseIntOrDefault(value, getBrightness()));
                break;
            case "SET_ONLINE":
                api.setLinkAlive(true);
                break;
            case "SET_OFFLINE":
                api.setLinkAlive(false);
                break;
            case "SIMULATE_FAULT":
                api.setErrorCode((value == null || value.isBlank()) ? "LED Driver Overheat" : value);
                break;
            case "CLEAR_FAULT":
                api.setErrorCode("NONE");
                break;
            default:
                System.out.println("Unknown command for VendorALightAdapter: " + command);
        }
    }

    private int parseIntOrDefault(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    @Override
    public String toString() {
        return getStatus();
    }
}
