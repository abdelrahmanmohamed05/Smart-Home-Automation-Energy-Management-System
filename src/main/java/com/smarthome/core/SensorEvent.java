package com.smarthome.core;

import java.time.Instant;
import java.util.Objects;


public final class SensorEvent {
    private final String sensorId;
    private final String sensorName;
    private final String sensorKind;
    private final double value;
    private final Instant capturedAt;

    public SensorEvent(String sensorId, String sensorName, String sensorKind, double value) {
        this.sensorId = requireText(sensorId, "sensorId");
        this.sensorName = requireText(sensorName, "sensorName");
        this.sensorKind = requireText(sensorKind, "sensorKind");
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Sensor value must be a finite number.");
        }
        this.value = value;
        this.capturedAt = Instant.now();
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null.");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value;
    }

    public String getSensorId() {
        return sensorId;
    }

    public String getSensorName() {
        return sensorName;
    }

    public String getSensorKind() {
        return sensorKind;
    }

    public double getValue() {
        return value;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }
}