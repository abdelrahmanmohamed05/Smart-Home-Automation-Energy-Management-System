package com.smarthome.alerts;

import com.smarthome.core.SensorEvent;


@FunctionalInterface
public interface Observer {
    void update(SensorEvent event);
}