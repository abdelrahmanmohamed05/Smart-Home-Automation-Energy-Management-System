package com.smarthome.energy;

public class AwayPolicy implements EnergyPolicy {
    public String getName() {
        return "Away";
    }

    public boolean shouldBeOn(String deviceType, int hour) {
        if (deviceType.equals("Light")) {
            return hour >= 19 && hour < 21;
        }
        if (deviceType.equals("Thermostat")) {
            return hour >= 16 && hour < 18;
        }
        return false;
    }
}
