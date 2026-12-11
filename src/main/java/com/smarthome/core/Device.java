package com.smarthome.core;

/**
 * Common Device interface agreed on by the team (Members 2, 3, 4, 5, 6).
 */
public interface Device {
    String getId();
    String getName();
    String getType();
    String getStatus();
    DeviceState getState();
    void applyCommand(String command, String value);
}
