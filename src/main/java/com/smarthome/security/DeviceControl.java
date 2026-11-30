package com.smarthome.security;

public interface DeviceControl {
    void turnOn();
    void turnOff();
    void changeSettings(String setting);
    String getStatus();
}
