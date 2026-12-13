package com.smarthome.ui;

import com.smarthome.alerts.Alert;
import com.smarthome.alerts.AlertManager;
import com.smarthome.alerts.Observer;
import com.smarthome.alerts.SensorFeed;
import com.smarthome.core.SensorEvent;
import com.smarthome.devices.Sensor;
import com.smarthome.devices.VendorAFactory;
import com.smarthome.devices.VendorBFactory;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;


public class DashboardView implements Observer {
    private final VBox root = new VBox(10);
    private final SensorFeed feed = new SensorFeed();
    private final AlertManager alertManager = new AlertManager();
    private final Sensor temperatureSensor = new VendorAFactory()
            .createSensor("TEMP-1", "Living Room Temperature");
    private final Sensor powerSensor = new VendorBFactory()
            .createSensor("POWER-1", "Whole Home Power");
    private final ListView<String> readings = new ListView<>();
    private final ListView<String> alerts = new ListView<>();

    public DashboardView() {
        root.setPadding(new Insets(15));
        feed.subscribe(this);
        feed.subscribe(alertManager);

        Button normalButton = new Button("Normal readings");
        Button warningButton = new Button("Simulate warning");
        Button criticalButton = new Button("Simulate critical");
        normalButton.setOnAction(event -> publishReadings(24, 500));
        warningButton.setOnAction(event -> publishReadings(32, 1800));
        criticalButton.setOnAction(event -> publishReadings(38, 3600));

        root.getChildren().addAll(
                new Label("Live Sensor Monitoring"),
                new HBox(8, normalButton, warningButton, criticalButton),
                new Label("Latest readings"),
                readings,
                new Label("Alerts (routed by urgency)"),
                alerts
        );
        readings.setPrefHeight(120);
        alerts.setPrefHeight(160);
        publishReadings(temperatureSensor.readValue(), powerSensor.readValue());
    }

    private void publishReadings(double temperature, double power) {
        temperatureSensor.setSimulatedValue(temperature);
        powerSensor.setSimulatedValue(power);
        feed.publish(temperatureSensor);
        feed.publish(powerSensor);
        refreshAlerts();
    }

    @Override
    public void update(SensorEvent event) {
        String reading = event.getSensorName() + ": " + String.format("%.1f", event.getValue());
        readings.getItems().removeIf(item -> item.startsWith(event.getSensorName() + ":"));
        readings.getItems().add(reading);
    }

    private void refreshAlerts() {
        alerts.getItems().setAll(alertManager.getAlerts().stream()
                .map(this::formatAlert)
                .toList());
    }

    private String formatAlert(Alert alert) {
        return alert.getSeverity() + " - " + alert.getMessage() + " -> " + alert.getRecipient();
    }

    public Parent getView() {
        return root;
    }
}