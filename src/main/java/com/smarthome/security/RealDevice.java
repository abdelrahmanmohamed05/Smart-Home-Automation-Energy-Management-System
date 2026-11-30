package com.smarthome.security;

public class RealDevice implements DeviceControl {
    private String deviceName;
    private boolean isOn;
    private String currentSetting;

    public RealDevice(String deviceName) {
        this.deviceName = deviceName;
        this.isOn = false;
        this.currentSetting = "Default";
    }

    public String getDeviceName() {
        return deviceName;
    }

    @Override
    public void turnOn() {
        isOn = true;
        System.out.println(deviceName + " is turned ON.");
    }

    @Override
    public void turnOff() {
        isOn = false;
        System.out.println(deviceName + " is turned OFF.");
    }

    @Override
    public void changeSettings(String setting) {
        this.currentSetting = setting;
        System.out.println(deviceName + " settings changed to: " + setting);
    }

    @Override
    public String getStatus() {
        return deviceName + " [Power: " + (isOn ? "ON" : "OFF") + ", Setting: " + currentSetting + "]";
    }
}
