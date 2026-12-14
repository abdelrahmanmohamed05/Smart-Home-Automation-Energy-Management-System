package com.smarthome.energy;

import com.smarthome.core.Device;
import com.smarthome.core.DeviceState;

public abstract class DeviceDecorator implements Device {
    protected Device device;

    public DeviceDecorator(Device device) {
        this.device = device;
    }

    public String getId() { return device.getId(); }
    public String getName() { return device.getName(); }
    public String getType() { return device.getType(); }
    public String getStatus() { return device.getStatus(); }
    public DeviceState getState() { return device.getState(); }

    public void applyCommand(String command, String value) {
        device.applyCommand(command, value);
    }
}
