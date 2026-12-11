package com.smarthome.core;

/**
 * Simple state holder shared across all smart home devices.
 */
public class DeviceState {
    private boolean on;
    private String connectionStatus;
    private String faultMessage;
    private String settingSummary;

    public DeviceState(boolean on, String connectionStatus, String faultMessage, String settingSummary) {
        this.on = on;
        this.connectionStatus = connectionStatus;
        this.faultMessage = faultMessage;
        this.settingSummary = settingSummary;
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
    }

    public String getConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(String connectionStatus) {
        this.connectionStatus = connectionStatus;
    }

    public String getFaultMessage() {
        return faultMessage;
    }

    public void setFaultMessage(String faultMessage) {
        this.faultMessage = faultMessage;
    }

    public boolean hasFault() {
        return faultMessage != null && !faultMessage.equalsIgnoreCase("None") && !faultMessage.isEmpty();
    }

    public String getSettingSummary() {
        return settingSummary;
    }

    public void setSettingSummary(String settingSummary) {
        this.settingSummary = settingSummary;
    }

    @Override
    public String toString() {
        String power = on ? "ON" : "OFF";
        String fault = hasFault() ? "FAULT (" + faultMessage + ")" : "OK";
        return "Power: " + power
                + " | Connection: " + connectionStatus
                + " | Health: " + fault
                + " | Setting: " + settingSummary;
    }
}
