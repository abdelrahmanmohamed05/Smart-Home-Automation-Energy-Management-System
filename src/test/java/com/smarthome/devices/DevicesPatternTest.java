package com.smarthome.devices;

import com.smarthome.core.Device;
import com.smarthome.devices.vendor_apis.VendorALightAPI;
import com.smarthome.devices.vendor_apis.VendorBThermostatAPI;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DevicesPatternTest {

    @Test
    void abstractFactoryCreatesFullVendorAFamilyBehindDeviceInterface() {
        DeviceFactory factory = new VendorAFactory();

        Light light = factory.createLight("L1", "Hall Light");
        Thermostat thermostat = factory.createThermostat("T1", "Hall Thermostat");
        Plug plug = factory.createPlug("P1", "Desk Plug");
        Sensor sensor = factory.createSensor("S1", "Temp Sensor");

        assertEquals("Light", light.getType());
        assertEquals("Thermostat", thermostat.getType());
        assertEquals("Plug", plug.getType());
        assertEquals("Sensor", sensor.getType());

        assertTrue(light.getStatus().startsWith("[Vendor A]"));
        assertTrue(thermostat.getStatus().startsWith("[Vendor A]"));
        assertTrue(plug.getStatus().startsWith("[Vendor A]"));
        assertTrue(sensor.getStatus().startsWith("[Vendor A]"));
    }

    @Test
    void abstractFactoryCreatesFullVendorBFamilyBehindDeviceInterface() {
        DeviceFactory factory = new VendorBFactory();

        Light light = factory.createLight("L2", "Room Light");
        Thermostat thermostat = factory.createThermostat("T2", "Room Thermostat");
        Plug plug = factory.createPlug("P2", "TV Plug");
        Sensor sensor = factory.createSensor("S2", "Power Sensor");

        assertEquals("Light", light.getType());
        assertEquals("Thermostat", thermostat.getType());
        assertEquals("Plug", plug.getType());
        assertEquals("Sensor", sensor.getType());

        assertTrue(light.getStatus().startsWith("[Vendor B]"));
        assertTrue(thermostat.getStatus().startsWith("[Vendor B]"));
    }

    @Test
    void vendorALightAdapterTranslatesBrightnessAndPowerToVendorApi() {
        VendorALightAPI api = new VendorALightAPI("VA-1", "Bedside Light");
        Light adapter = new VendorALightAdapter(api);

        adapter.applyCommand("TURN_ON", "");
        assertEquals(1, api.getPowerBit());
        assertTrue(adapter.getState().isOn());

        adapter.applyCommand("SET_BRIGHTNESS", "65");
        assertEquals(650, api.getLumens());
        assertEquals(65, adapter.getBrightness());

        adapter.applyCommand("TURN_OFF", "");
        assertEquals(0, api.getPowerBit());
        assertFalse(adapter.getState().isOn());
    }

    @Test
    void vendorBThermostatAdapterConvertsCelsiusToFahrenheitAndModeCodes() {
        VendorBThermostatAPI api = new VendorBThermostatAPI("VB-1", "Living Thermostat");
        Thermostat adapter = new VendorBThermostatAdapter(api);

        adapter.applyCommand("SET_TEMP", "25.0");
        assertEquals(77.0, api.readTargetFahrenheit(), 0.01);
        assertEquals(25.0, adapter.getTargetTemperature(), 0.01);

        adapter.applyCommand("SET_MODE", "COOL");
        assertEquals(VendorBThermostatAPI.MODE_COOL, api.getHvacModeCode());
        assertEquals("COOL", adapter.getMode());
    }

    @Test
    void catalogAndConnectionFaultStatusWorkThroughUnifiedDeviceInterface() {
        DeviceCatalog catalog = new DeviceCatalog();
        Device light = catalog.registerUsingFactory(new VendorAFactory(), "Light", "Porch Light");
        Device thermo = catalog.registerUsingFactory(new VendorBFactory(), "Thermostat", "Main Thermo");

        assertEquals(2, catalog.getAllDevices().size());
        assertEquals(light, catalog.findById(light.getId()));

        light.applyCommand("SET_OFFLINE", "");
        assertEquals("OFFLINE", light.getState().getConnectionStatus());

        thermo.applyCommand("SIMULATE_FAULT", "Low Battery");
        assertTrue(thermo.getState().hasFault());
        assertEquals("Low Battery", thermo.getState().getFaultMessage());

        thermo.applyCommand("CLEAR_FAULT", "");
        assertFalse(thermo.getState().hasFault());
    }
}
