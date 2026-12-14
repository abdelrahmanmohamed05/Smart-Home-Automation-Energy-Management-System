package com.smarthome.energy;

public class EcoPolicy implements EnergyPolicy {
    public String getName() {
        return "Eco";
    }

    public boolean shouldBeOn(String deviceType, int hour) {
        if (deviceType.equals("Light")) {
            return hour >= 18 && hour < 23;
        }
        if (deviceType.equals("Thermostat")) {
            return (hour >= 6 && hour < 9) || (hour >= 17 && hour < 23);
        }
        return hour >= 9 && hour < 17;
    }
}
