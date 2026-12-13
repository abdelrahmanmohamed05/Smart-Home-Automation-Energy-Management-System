package com.smarthome.alerts;

import com.smarthome.core.SensorEvent;
import com.smarthome.devices.Sensor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class SensorFeed {
    private final List<Observer> observers = new ArrayList<>();

    public void subscribe(Observer observer) {
        observers.add(Objects.requireNonNull(observer, "observer must not be null."));
    }

    public void unsubscribe(Observer observer) {
        observers.remove(observer);
    }

    public SensorEvent publish(Sensor sensor) {
        Objects.requireNonNull(sensor, "sensor must not be null.");
        SensorEvent event = new SensorEvent(
                sensor.getId(),
                sensor.getName(),
                sensor.getSensorKind(),
                sensor.readValue()
        );
        for (Observer observer : List.copyOf(observers)) {
            observer.update(event);
        }
        return event;
    }
}
