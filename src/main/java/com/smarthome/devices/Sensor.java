package com.smarthome.devices;

import com.smarthome.core.Device;

/**
 * Abstract Product: Smart Sensor.
 */
public interface Sensor extends Device {
    String getSensorKind();
    double readValue();
    void setSimulatedValue(double value);
}
