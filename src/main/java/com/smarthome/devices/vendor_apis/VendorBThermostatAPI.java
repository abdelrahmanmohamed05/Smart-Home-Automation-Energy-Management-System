package com.smarthome.devices.vendor_apis;

/**
 * Simulated third-party SDK for Vendor B thermostats.
 * Notice it uses Fahrenheit and numeric HVAC mode codes (0..3),
 * which do not match our application's Celsius/String Thermostat interface.
 */
public class VendorBThermostatAPI {
    public static final int MODE_OFF = 0;
    public static final int MODE_HEAT = 1;
    public static final int MODE_COOL = 2;
    public static final int MODE_AUTO = 3;

    private final String unitCode;
    private final String unitName;
    private boolean unitEnabled;
    private double targetFahrenheit;
    private int hvacModeCode;
    private boolean wifiConnected;
    private String diagnosticAlert; // "NONE" when healthy

    public VendorBThermostatAPI(String unitCode, String unitName) {
        this.unitCode = unitCode;
        this.unitName = unitName;
        this.unitEnabled = true;
        this.targetFahrenheit = 71.6; // 22.0 C
        this.hvacModeCode = MODE_AUTO;
        this.wifiConnected = true;
        this.diagnosticAlert = "NONE";
    }

    public String getUnitCode() {
        return unitCode;
    }

    public String getUnitName() {
        return unitName;
    }

    public void enableUnit(boolean enable) {
        this.unitEnabled = enable;
        System.out.println("[VendorB Thermostat API] " + unitName + " enabled = " + enable);
    }

    public boolean isUnitEnabled() {
        return unitEnabled;
    }

    public void updateTargetFahrenheit(double fahrenheit) {
        this.targetFahrenheit = fahrenheit;
        System.out.println("[VendorB Thermostat API] " + unitName + " target set to " + String.format("%.1f", fahrenheit) + " F");
    }

    public double readTargetFahrenheit() {
        return targetFahrenheit;
    }

    public void setHvacModeCode(int hvacModeCode) {
        this.hvacModeCode = hvacModeCode;
        System.out.println("[VendorB Thermostat API] " + unitName + " mode code = " + hvacModeCode);
    }

    public int getHvacModeCode() {
        return hvacModeCode;
    }

    public boolean isWifiConnected() {
        return wifiConnected;
    }

    public void setWifiConnected(boolean wifiConnected) {
        this.wifiConnected = wifiConnected;
    }

    public String getDiagnosticAlert() {
        return diagnosticAlert;
    }

    public void setDiagnosticAlert(String diagnosticAlert) {
        this.diagnosticAlert = (diagnosticAlert == null || diagnosticAlert.isBlank()) ? "NONE" : diagnosticAlert;
    }
}
