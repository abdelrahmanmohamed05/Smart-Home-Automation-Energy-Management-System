package com.smarthome.energy;

import com.smarthome.core.Device;

public class EnergyMeteredDevice extends DeviceDecorator {
    private double watts;
    private double kwh = 0;

    public EnergyMeteredDevice(Device device, double watts) {
        super(device);
        this.watts = watts;
    }

    public void recordHour() {
        if (getState().isOn()) {
            kwh += watts / 1000;
        }
    }

    public double getKwh() {
        return kwh;
    }
}
