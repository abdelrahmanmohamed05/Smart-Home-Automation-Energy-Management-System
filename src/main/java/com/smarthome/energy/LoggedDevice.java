package com.smarthome.energy;

import com.smarthome.core.Device;
import java.util.List;

public class LoggedDevice extends DeviceDecorator {
    private List<String> log;

    public LoggedDevice(Device device, List<String> log) {
        super(device);
        this.log = log;
    }

    @Override
    public void applyCommand(String command, String value) {
        log.add(getName() + ": " + command);
        super.applyCommand(command, value);
    }
}
