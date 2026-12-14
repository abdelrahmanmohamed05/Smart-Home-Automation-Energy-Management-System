package com.smarthome.groups;

import com.smarthome.core.Device;
import java.util.List;

/** Common interface for device leaves and composites. */
public interface DeviceComponent {
    String getName();

    void applyCommand(String command, String value);

    List<Device> getDevices();
}