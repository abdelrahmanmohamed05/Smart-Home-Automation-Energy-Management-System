package com.smarthome.energy;

public interface EnergyPolicy {
    String getName();
    boolean shouldBeOn(String deviceType, int hour);
}
