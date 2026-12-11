package com.smarthome.devices;

import com.smarthome.core.DeviceState;
import com.smarthome.devices.vendor_apis.VendorBThermostatAPI;

/**
 * Adapter (Structural Pattern):
 * Translates VendorBThermostatAPI (Fahrenheit, numeric mode codes)
 * into our application's Thermostat / Device interface (Celsius, String mode).
 */
public class VendorBThermostatAdapter implements Thermostat {
    private final VendorBThermostatAPI api;

    public VendorBThermostatAdapter(VendorBThermostatAPI api) {
        this.api = api;
    }

    @Override
    public String getId() {
        return api.getUnitCode();
    }

    @Override
    public String getName() {
        return api.getUnitName();
    }

    @Override
    public String getType() {
        return "Thermostat";
    }

    @Override
    public void setTargetTemperature(double celsius) {
        double fahrenheit = (celsius * 9.0 / 5.0) + 32.0;
        api.updateTargetFahrenheit(fahrenheit);
    }

    @Override
    public double getTargetTemperature() {
        double celsius = (api.readTargetFahrenheit() - 32.0) * 5.0 / 9.0;
        return Math.round(celsius * 10.0) / 10.0;
    }

    @Override
    public void setMode(String mode) {
        if (mode == null) {
            return;
        }
        switch (mode.trim().toUpperCase()) {
            case "OFF":
                api.setHvacModeCode(VendorBThermostatAPI.MODE_OFF);
                api.enableUnit(false);
                break;
            case "HEAT":
                api.enableUnit(true);
                api.setHvacModeCode(VendorBThermostatAPI.MODE_HEAT);
                break;
            case "COOL":
                api.enableUnit(true);
                api.setHvacModeCode(VendorBThermostatAPI.MODE_COOL);
                break;
            default:
                api.enableUnit(true);
                api.setHvacModeCode(VendorBThermostatAPI.MODE_AUTO);
                break;
        }
    }

    @Override
    public String getMode() {
        switch (api.getHvacModeCode()) {
            case VendorBThermostatAPI.MODE_OFF:
                return "OFF";
            case VendorBThermostatAPI.MODE_HEAT:
                return "HEAT";
            case VendorBThermostatAPI.MODE_COOL:
                return "COOL";
            default:
                return "AUTO";
        }
    }

    @Override
    public DeviceState getState() {
        String connection = api.isWifiConnected() ? "ONLINE" : "OFFLINE";
        String fault = "NONE".equalsIgnoreCase(api.getDiagnosticAlert()) ? "None" : api.getDiagnosticAlert();
        String summary = String.format("%.1f C (%s)", getTargetTemperature(), getMode());
        return new DeviceState(api.isUnitEnabled(), connection, fault, summary);
    }

    @Override
    public String getStatus() {
        return "[Vendor B] " + getName() + " (Thermostat) | " + getState();
    }

    @Override
    public void applyCommand(String command, String value) {
        if (command == null) {
            return;
        }
        switch (command.trim().toUpperCase()) {
            case "TURN_ON":
            case "ON":
                api.enableUnit(true);
                if (api.getHvacModeCode() == VendorBThermostatAPI.MODE_OFF) {
                    api.setHvacModeCode(VendorBThermostatAPI.MODE_AUTO);
                }
                break;
            case "TURN_OFF":
            case "OFF":
                api.enableUnit(false);
                break;
            case "SET_TEMP":
            case "TEMP":
            case "SET":
                setTargetTemperature(parseDoubleOrDefault(value, getTargetTemperature()));
                break;
            case "SET_MODE":
            case "MODE":
                setMode(value);
                break;
            case "SET_ONLINE":
                api.setWifiConnected(true);
                break;
            case "SET_OFFLINE":
                api.setWifiConnected(false);
                break;
            case "SIMULATE_FAULT":
                api.setDiagnosticAlert((value == null || value.isBlank()) ? "Sensor Drift" : value);
                break;
            case "CLEAR_FAULT":
                api.setDiagnosticAlert("NONE");
                break;
            default:
                System.out.println("Unknown command for VendorBThermostatAdapter: " + command);
        }
    }

    private double parseDoubleOrDefault(String value, double fallback) {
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
