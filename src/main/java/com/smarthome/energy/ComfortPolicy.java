package com.smarthome.energy;

public class ComfortPolicy implements EnergyPolicy {
    public String getName() {
        return "Comfort";
    }

    public boolean shouldBeOn(String deviceType, int hour) {
        if (deviceType.equals("Light")) {
            return hour >= 17;
        }
        if (deviceType.equals("Thermostat")) {
            return true;
        }
        return hour >= 8;
    }
}
