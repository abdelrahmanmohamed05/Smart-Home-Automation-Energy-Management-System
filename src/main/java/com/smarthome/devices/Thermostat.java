package com.smarthome.devices;

import com.smarthome.core.Device;

/**
 * Abstract Product: Smart Thermostat.
 */
public interface Thermostat extends Device {
    void setTargetTemperature(double celsius);
    double getTargetTemperature();
    void setMode(String mode);
    String getMode();
}
