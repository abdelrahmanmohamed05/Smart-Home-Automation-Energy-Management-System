package com.smarthome.alerts;

import com.smarthome.core.SensorEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;


public class AlertManager implements Observer {
    private final AlertHandler firstHandler;
    private final List<Alert> alerts = new ArrayList<>();

    public AlertManager() {
        InfoHandler infoHandler = new InfoHandler();
        WarningHandler warningHandler = new WarningHandler();
        infoHandler.setNext(warningHandler).setNext(new CriticalHandler());
        this.firstHandler = infoHandler;
    }

    @Override
    public void update(SensorEvent event) {
        Objects.requireNonNull(event, "event must not be null.");
        AlertSeverity severity = classify(event);
        String message = String.format(
                Locale.ROOT,
                "%s reading from %s: %.1f",
                event.getSensorKind(),
                event.getSensorName(),
                event.getValue()
        );
        Alert alert = new Alert(event, severity, message);
        firstHandler.handle(alert);
        alerts.add(alert);
        System.out.println("[" + severity + "] " + message + " -> " + alert.getRecipient());
    }

    public List<Alert> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }

    private AlertSeverity classify(SensorEvent event) {
        return switch (event.getSensorKind().toLowerCase(Locale.ROOT)) {
            case "temperature" -> event.getValue() <= 28
                    ? AlertSeverity.INFO
                    : event.getValue() <= 35 ? AlertSeverity.WARNING : AlertSeverity.CRITICAL;
            case "powermeter", "power" -> event.getValue() < 1500
                    ? AlertSeverity.INFO
                    : event.getValue() < 3000 ? AlertSeverity.WARNING : AlertSeverity.CRITICAL;
            default -> throw new IllegalArgumentException(
                    "Unsupported sensor kind: " + event.getSensorKind()
            );
        };
    }
}