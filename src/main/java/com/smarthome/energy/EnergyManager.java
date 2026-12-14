package com.smarthome.energy;

import com.smarthome.core.Device;
import com.smarthome.devices.Plug;
import java.util.ArrayList;
import java.util.List;

public class EnergyManager {
    private EnergyPolicy policy = new ComfortPolicy();
    private List<Device> devices;
    private List<EnergyMeteredDevice> meters = new ArrayList<>();
    private List<String> log = new ArrayList<>();

    public EnergyManager(List<Device> devices) {
        this.devices = devices;
    }

    public void setPolicy(EnergyPolicy policy) {
        this.policy = policy;
    }

    public double runDay() {
        meters.clear();
        log.clear();
        double total = 0;
        for (Device device : devices) {
            if (!device.getType().equals("Sensor")) {
                total += simulate(device);
            }
        }
        return total;
    }

    private double simulate(Device device) {
        boolean wasOn = device.getState().isOn();
        double load = device instanceof Plug ? ((Plug) device).getPowerWatts() : 0;

        EnergyMeteredDevice meter = new EnergyMeteredDevice(device, getWatts(device.getType()));
        Device logged = new LoggedDevice(meter, log);
        for (int hour = 0; hour < 24; hour++) {
            boolean on = policy.shouldBeOn(device.getType(), hour);
            if (on != logged.getState().isOn()) {
                logged.applyCommand(on ? "TURN_ON" : "TURN_OFF", "");
            }
            meter.recordHour();
        }
        meters.add(meter);

        // put the device back the way it was before the simulation
        device.applyCommand(wasOn ? "TURN_ON" : "TURN_OFF", "");
        if (device instanceof Plug) {
            ((Plug) device).setPowerWatts(load);
        }
        return meter.getKwh();
    }

    private double getWatts(String type) {
        if (type.equals("Thermostat")) {
            return 1500;
        }
        if (type.equals("Plug")) {
            return 120;
        }
        return 60;
    }

    public List<EnergyMeteredDevice> getMeters() {
        return meters;
    }

    public List<String> getLog() {
        return log;
    }
}
