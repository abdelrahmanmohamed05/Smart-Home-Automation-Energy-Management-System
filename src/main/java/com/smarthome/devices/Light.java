package com.smarthome.devices;

import com.smarthome.core.Device;

/**
 * Abstract Product: Smart Light.
 */
public interface Light extends Device {
    void turnOn();
    void turnOff();
    void setBrightness(int brightness);
    int getBrightness();
}
