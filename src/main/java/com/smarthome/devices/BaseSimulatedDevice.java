package com.smarthome.devices;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceState;

/**
 * Simple shared base class for simulated vendor devices so subclasses stay short and clean.
 */
public abstract class BaseSimulatedDevice implements Device {
    private final String id;
    private final String name;
    private final String vendor;
    private final String type;
    protected final DeviceState state;

    protected BaseSimulatedDevice(String id, String name, String vendor, String type, String initialSetting) {
        this.id = id;
        this.name = name;
        this.vendor = vendor;
        this.type = type;
        this.state = new DeviceState(false, "ONLINE", "None", initialSetting);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public DeviceState getState() {
        return state;
    }

    @Override
    public String getStatus() {
        return "[" + vendor + "] " + name + " (" + type + ") | " + state;
    }

    protected boolean handleCommonCommand(String command, String value) {
        if (command == null) {
            return true;
        }
        switch (command.trim().toUpperCase()) {
            case "TURN_ON":
            case "ON":
                state.setOn(true);
                return true;
            case "TURN_OFF":
            case "OFF":
                state.setOn(false);
                return true;
            case "SET_ONLINE":
                state.setConnectionStatus("ONLINE");
                return true;
            case "SET_OFFLINE":
                state.setConnectionStatus("OFFLINE");
                return true;
            case "SIMULATE_FAULT":
                state.setFaultMessage((value == null || value.isBlank()) ? "Hardware Fault" : value);
                return true;
            case "CLEAR_FAULT":
                state.setFaultMessage("None");
                return true;
            default:
                return false;
        }
    }

    protected int parseIntOrDefault(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    protected double parseDoubleOrDefault(String value, double fallback) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    @Override
    public String toString() {
        return getStatus();
    }
}
