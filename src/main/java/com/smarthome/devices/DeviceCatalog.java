package com.smarthome.devices;

import com.smarthome.core.Device;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simple in-memory Device Catalog used by the GUI and other modules.
 */
public class DeviceCatalog {
    private final List<Device> devices = new ArrayList<>();
    private int nextId = 1;

    public Device registerUsingFactory(DeviceFactory factory, String deviceType, String name) {
        String id = "DEV-" + nextId++;
        String cleanName = (name == null || name.isBlank()) ? (factory.getVendorName() + " " + deviceType) : name.trim();

        Device device;
        switch (deviceType.trim().toUpperCase()) {
            case "LIGHT":
                device = factory.createLight(id, cleanName);
                break;
            case "THERMOSTAT":
                device = factory.createThermostat(id, cleanName);
                break;
            case "PLUG":
                device = factory.createPlug(id, cleanName);
                break;
            case "SENSOR":
                device = factory.createSensor(id, cleanName);
                break;
            default:
                throw new IllegalArgumentException("Unknown device type: " + deviceType);
        }

        devices.add(device);
        return device;
    }

    public void addDevice(Device device) {
        if (device != null) {
            devices.add(device);
        }
    }

    public List<Device> getAllDevices() {
        return Collections.unmodifiableList(devices);
    }

    public Device findById(String id) {
        for (Device device : devices) {
            if (device.getId().equals(id)) {
                return device;
            }
        }
        return null;
    }
}
