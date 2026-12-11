package com.smarthome.devices;

import com.smarthome.devices.vendor_apis.VendorBThermostatAPI;

/**
 * Concrete Factory (Abstract Factory Pattern):
 * Creates the Vendor B family of devices.
 * Notice createThermostat returns a VendorBThermostatAdapter wrapping VendorBThermostatAPI.
 */
public class VendorBFactory implements DeviceFactory {
    @Override
    public String getVendorName() {
        return "Vendor B";
    }

    @Override
    public Light createLight(String id, String name) {
        return new VendorBLight(id, name);
    }

    @Override
    public Thermostat createThermostat(String id, String name) {
        return new VendorBThermostatAdapter(new VendorBThermostatAPI(id, name));
    }

    @Override
    public Plug createPlug(String id, String name) {
        return new VendorBPlug(id, name);
    }

    @Override
    public Sensor createSensor(String id, String name) {
        return new VendorBSensor(id, name);
    }
}
