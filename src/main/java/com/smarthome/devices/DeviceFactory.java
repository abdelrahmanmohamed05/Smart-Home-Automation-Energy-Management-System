package com.smarthome.devices;

/**
 * Abstract Factory for creating a family of smart devices from one vendor.
 */
public interface DeviceFactory {
    String getVendorName();
    Light createLight(String id, String name);
    Thermostat createThermostat(String id, String name);
    Plug createPlug(String id, String name);
    Sensor createSensor(String id, String name);
}
