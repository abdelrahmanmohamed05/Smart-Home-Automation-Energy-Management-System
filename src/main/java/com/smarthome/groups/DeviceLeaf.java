package com.smarthome.groups;

import com.smarthome.core.Device;
import java.util.List;
import java.util.Objects;

/** Adapts a device to the composite component interface. */
public class DeviceLeaf implements DeviceComponent {
    private final Device device;

    public DeviceLeaf(Device device) {
        this.device = Objects.requireNonNull(device, "device");
    }

    @Override
    public String getName() {
        return device.getName();
    }

    @Override
    public void applyCommand(String command, String value) {
        device.applyCommand(command, value);
    }

    @Override
    public List<Device> getDevices() {
        return List.of(device);
    }
}
