package com.smarthome.alerts;

import com.smarthome.core.SensorEvent;
import com.smarthome.devices.Sensor;
import com.smarthome.devices.VendorAFactory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MonitoringAlertsTest {

    @Test
    void sensorFeedNotifiesAllSubscribersAndAlertManagerRoutesBySeverity() {
        SensorFeed feed = new SensorFeed();
        AlertManager alertManager = new AlertManager();
        List<SensorEvent> dashboardReadings = new ArrayList<>();
        feed.subscribe(dashboardReadings::add);
        feed.subscribe(alertManager);

        Sensor temperature = new VendorAFactory().createSensor("T1", "Hall Temperature");
        temperature.setSimulatedValue(24);
        feed.publish(temperature);
        temperature.setSimulatedValue(32);
        feed.publish(temperature);
        temperature.setSimulatedValue(38);
        feed.publish(temperature);

        assertEquals(3, dashboardReadings.size());
        assertEquals(AlertSeverity.INFO, alertManager.getAlerts().get(0).getSeverity());
        assertEquals("Dashboard", alertManager.getAlerts().get(0).getRecipient());
        assertEquals(AlertSeverity.WARNING, alertManager.getAlerts().get(1).getSeverity());
        assertEquals("Homeowner", alertManager.getAlerts().get(1).getRecipient());
        assertEquals(AlertSeverity.CRITICAL, alertManager.getAlerts().get(2).getSeverity());
        assertEquals("Emergency Contact", alertManager.getAlerts().get(2).getRecipient());
    }

    @Test
    void unsubscribedObserverStopsReceivingSensorReadings() {
        SensorFeed feed = new SensorFeed();
        List<SensorEvent> readings = new ArrayList<>();
        Observer observer = readings::add;
        feed.subscribe(observer);
        feed.unsubscribe(observer);

        feed.publish(new VendorAFactory().createSensor("T1", "Hall Temperature"));

        assertEquals(0, readings.size());
    }
}
