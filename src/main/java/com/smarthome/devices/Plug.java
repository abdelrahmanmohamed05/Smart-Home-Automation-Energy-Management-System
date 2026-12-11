package com.smarthome.devices;

import com.smarthome.core.Device;

/**
 * Abstract Product: Smart Power Plug.
 */
public interface Plug extends Device {
    void turnOn();
    void turnOff();
    double getPowerWatts();
    void setPowerWatts(double watts);
}
