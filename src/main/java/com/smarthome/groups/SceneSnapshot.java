package com.smarthome.groups;

import com.smarthome.core.Device;
import java.util.List;

/** Immutable saved device state for a composite. */
public final class SceneSnapshot {
    private final List<SavedDeviceState> deviceStates;

    SceneSnapshot(List<SavedDeviceState> deviceStates) {
        this.deviceStates = List.copyOf(deviceStates);
    }

    List<SavedDeviceState> deviceStates() {
        return deviceStates;
    }

    record SavedDeviceState(
            Device device,
            boolean on,
            String connectionStatus,
            String faultMessage,
            String settingSummary) {
    }
}