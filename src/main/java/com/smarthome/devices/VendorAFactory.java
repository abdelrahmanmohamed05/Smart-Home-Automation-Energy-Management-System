package com.smarthome.devices;

import com.smarthome.devices.vendor_apis.VendorALightAPI;

/**
 * Concrete Factory (Abstract Factory Pattern):
 * Creates the Vendor A family of devices.
 * Notice createLight returns a VendorALightAdapter wrapping VendorALightAPI.
 */
public class VendorAFactory implements DeviceFactory {
    @Override
    public String getVendorName() {
        return "Vendor A";
    }

    @Override
    public Light createLight(String id, String name) {
        return new VendorALightAdapter(new VendorALightAPI(id, name));
    }

    @Override
    public Thermostat createThermostat(String id, String name) {
        return new VendorAThermostat(id, name);
    }

    @Override
    public Plug createPlug(String id, String name) {
        return new VendorAPlug(id, name);
    }

    @Override
    public Sensor createSensor(String id, String name) {
        return new VendorASensor(id, name);
    }
}
